from concurrent.futures import ThreadPoolExecutor
from datetime import datetime
from ipaddress import IPv4Network
from pathlib import Path
import json
import re
import socket
import subprocess
import time

import requests
from scapy.all import ARP, Ether, srp

# ============================
# CONFIG
# ============================

BASE_DIR = Path(__file__).resolve().parent.parent
DATA_DIR = BASE_DIR / "dados"
OUTPUT_FILE = DATA_DIR / "monitoramento.json"
DEFAULT_NETWORK = "192.168.15.0/24"
API_URL = "http://localhost:8080/api/monitoring"
INTERVAL = 30
PING_COUNT = 4
PING_TIMEOUT_MS = 1000

# Arquivo principal do monitoramento.
# Toda a coleta, persistencia e envio de metricas fica centralizada aqui.


# ============================
# ARP SCAN (SCAPY)
# ============================

def detect_subnet_mask(local_ip):
    try:
        process = subprocess.run(
            ["ipconfig"],
            capture_output=True,
            text=True,
            errors="ignore",
        )
        output = process.stdout

        blocks = re.split(r"\r?\n\s*\r?\n", output)
        mask_pattern = re.compile(
            r"(?:subnet mask|sub-rede)[^:]*:\s*([0-9.]+)",
            re.IGNORECASE,
        )

        for block in blocks:
            if local_ip not in block:
                continue

            match = mask_pattern.search(block)
            if match:
                return match.group(1)
    except OSError:
        pass

    return None


def detect_local_network():
    try:
        with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as sock:
            sock.connect(("8.8.8.8", 80))
            local_ip = sock.getsockname()[0]

        subnet_mask = detect_subnet_mask(local_ip)
        cidr_source = subnet_mask if subnet_mask else "24"
        network = IPv4Network(f"{local_ip}/{cidr_source}", strict=False)
        return str(network)
    except OSError:
        return DEFAULT_NETWORK


def arp_scan():
    network = detect_local_network()
    print(f"[*] Escaneando rede (Scapy) em {network}...")

    arp = ARP(pdst=network)
    ether = Ether(dst="ff:ff:ff:ff:ff:ff")
    packet = ether / arp

    result = srp(packet, timeout=2, verbose=0)[0]

    devices = []
    for _, received in result:
        devices.append({
            "ip": received.psrc,
            "mac": received.hwsrc,
        })

    return devices


# ============================
# PING E METRICAS
# ============================

def calculate_jitter(latencies):
    if len(latencies) < 2:
        return 0.0

    variations = [
        abs(latencies[index] - latencies[index - 1])
        for index in range(1, len(latencies))
    ]
    return round(sum(variations) / len(variations), 2)


def calculate_packet_loss(sent_packets, received_packets):
    if sent_packets <= 0:
        return 100.0

    lost_packets = sent_packets - received_packets
    return round((lost_packets / sent_packets) * 100, 2)


def ping_host(ip):
    try:
        process = subprocess.run(
            ["ping", "-n", str(PING_COUNT), "-w", str(PING_TIMEOUT_MS), ip],
            capture_output=True,
            text=True,
            errors="ignore",
        )
        output = process.stdout.lower()

        ping_times = [
            int(value)
            for value in re.findall(r"(?:tempo|time)[=<]\s*(\d+)", output)
        ]
        sent_match = re.search(r"(?:enviados|sent)\s*=\s*(\d+)", output)
        received_match = re.search(r"(?:recebidos|received)\s*=\s*(\d+)", output)

        sent_packets = int(sent_match.group(1)) if sent_match else PING_COUNT
        received_packets = int(received_match.group(1)) if received_match else len(ping_times)

        latency = round(sum(ping_times) / len(ping_times), 2) if ping_times else None
        jitter = calculate_jitter(ping_times) if ping_times else None
        packet_loss = calculate_packet_loss(sent_packets, received_packets)
        status = "online" if received_packets > 0 else "offline"

        return {
            "status": status,
            "latencia_ms": latency,
            "jitter_ms": jitter,
            "perda_pacotes_percentual": packet_loss,
            "pacotes_enviados": sent_packets,
            "pacotes_recebidos": received_packets,
        }

    except (TimeoutError, OSError):
        return {
            "status": "offline",
            "latencia_ms": None,
            "jitter_ms": None,
            "perda_pacotes_percentual": 100.0,
            "pacotes_enviados": PING_COUNT,
            "pacotes_recebidos": 0,
        }


# ============================
# COLETA (PARALELA)
# ============================

def probe_device(device):
    ip = device["ip"]
    mac = device["mac"]
    ping_metrics = ping_host(ip)

    return {
        "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
        "ip": ip,
        "mac": mac,
        "status": ping_metrics["status"],
        "latencia_ms": ping_metrics["latencia_ms"],
        "jitter_ms": ping_metrics["jitter_ms"],
        "perda_pacotes_percentual": ping_metrics["perda_pacotes_percentual"],
        "pacotes_enviados": ping_metrics["pacotes_enviados"],
        "pacotes_recebidos": ping_metrics["pacotes_recebidos"],
    }


def collect_data():
    devices = arp_scan()
    print(f"[+] {len(devices)} dispositivos encontrados\n")

    with ThreadPoolExecutor(max_workers=50) as executor:
        results = list(executor.map(probe_device, devices))

    for device in results:
        latency_info = (
            f"{device['latencia_ms']} ms"
            if device["latencia_ms"] is not None
            else "sem resposta"
        )
        jitter_info = (
            f"{device['jitter_ms']} ms"
            if device["jitter_ms"] is not None
            else "n/a"
        )
        loss_info = f"{device['perda_pacotes_percentual']}%"
        print(
            f"  [{device['status'].upper():<7}] {device['ip']:<16} {device['mac']}  "
            f"latencia={latency_info}  jitter={jitter_info}  perda={loss_info}"
        )

    return results


# ============================
# ENVIO PARA A API (BATCH)
# ============================

def send_to_api(data):
    try:
        response = requests.post(
            f"{API_URL}/batch",
            json=data,
            timeout=5,
        )
        response.raise_for_status()
        result = response.json()
        print(f"[API] Enviados {result.get('quantidade', '?')} registros -> HTTP {response.status_code}")

    except requests.exceptions.ConnectionError:
        print("[API] ERRO: API indisponivel. Verifique se o Spring Boot esta rodando.")
    except requests.exceptions.Timeout:
        print("[API] ERRO: Timeout ao conectar na API.")
    except requests.exceptions.HTTPError as error:
        print(f"[API] ERRO HTTP: {error}")


# ============================
# SAVE LOCAL JSON (FALLBACK)
# ============================

def save_to_json(data, filename=OUTPUT_FILE):
    DATA_DIR.mkdir(parents=True, exist_ok=True)
    with open(filename, "a", encoding="utf-8") as file:
        for item in data:
            file.write(json.dumps(item, ensure_ascii=False) + "\n")
    print(f"[JSON] Salvo localmente em '{filename}'")


# ============================
# LOOP PRINCIPAL
# ============================

if __name__ == "__main__":
    try:
        while True:
            print("\n=========================")
            print(" Monitoramento de Rede")
            print("=========================\n")

            data = collect_data()
            send_to_api(data)
            save_to_json(data)

            print(f"\n[>] Proximo ciclo em {INTERVAL}s (Ctrl+C para encerrar)\n")
            time.sleep(INTERVAL)

    except KeyboardInterrupt:
        print("\n[!] Monitoramento encerrado pelo usuario.")
