import ipaddress
import json
import os
import platform
import re
import socket
import subprocess
import time
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime
from pathlib import Path

import requests
from scapy.all import ARP, Ether, conf, srp

# ==========================================
# CONFIGURACOES DO AGENTE (CLIENTE)
# ==========================================
conf.iface = os.getenv("MONITORING_IFACE", "Wi-Fi")
BASE_DIR = Path(__file__).resolve().parent
DATA_DIR = BASE_DIR / "../backup/"
OUTPUT_FILE = DATA_DIR / "monitoramento.json"

# API configuravel para ambiente local ou nuvem.
API_URL = os.getenv("MONITORING_API_URL", "http://localhost:8080/api/monitoring/batch")
API_TOKEN = os.getenv("MONITORING_API_TOKEN", "")

INTERVAL = int(os.getenv("MONITORING_INTERVAL", "30"))
PING_COUNT = int(os.getenv("MONITORING_PING_COUNT", "3"))
WORKERS = int(os.getenv("MONITORING_WORKERS", "50"))


def get_dynamic_network() -> str:
    """Descobre o IP local do cliente e assume a sub-rede /24."""
    try:
        with socket.socket(socket.AF_INET, socket.SOCK_DGRAM) as sock:
            sock.connect(("8.8.8.8", 80))
            local_ip = sock.getsockname()[0]

        network = ipaddress.IPv4Network(f"{local_ip}/24", strict=False)
        return str(network)
    except Exception as exc:
        print(f"[!] Erro ao detectar rede: {exc}. Usando fallback 192.168.0.0/24")
        return "192.168.0.0/24"


def calculate_jitter(latencies: list[float]) -> float:
    if len(latencies) < 2:
        return 0.0
    variations = [abs(latencies[index] - latencies[index - 1]) for index in range(1, len(latencies))]
    return round(sum(variations) / len(variations), 2)


def calculate_packet_loss(sent: int, received: int) -> float:
    if sent <= 0:
        return 100.0
    return round(((sent - received) / sent) * 100, 2)


def arp_scan(network: str) -> list[dict]:
    print(f"\n[*] Escaneando rede local do cliente: {network}")
    arp = ARP(pdst=network)
    ether = Ether(dst="ff:ff:ff:ff:ff:ff")
    packet = ether / arp
    result = srp(packet, timeout=2, verbose=0)[0]
    return [{"ip": received.psrc, "mac": received.hwsrc} for _, received in result]


def ping_host_cross_platform(ip: str) -> dict:
    """Faz ping e extrai metricas independente do sistema operacional."""
    os_name = platform.system().lower()

    if os_name == "windows":
        cmd = ["ping", "-n", str(PING_COUNT), "-w", "1000", ip]
        regex_time = r"(?:tempo|time)[=<]\s*(\d+)\s*ms"
    else:
        cmd = ["ping", "-c", str(PING_COUNT), "-W", "1", ip]
        regex_time = r"time=([\d.]+)\s*ms"

    try:
        process = subprocess.run(cmd, capture_output=True, text=True, errors="ignore")
        output = process.stdout.lower()
        ping_times = [float(value) for value in re.findall(regex_time, output)]

        sent_packets = PING_COUNT
        received_packets = len(ping_times)
        latency = round(sum(ping_times) / received_packets, 2) if ping_times else None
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
    except Exception:
        return {
            "status": "offline",
            "latencia_ms": None,
            "jitter_ms": None,
            "perda_pacotes_percentual": 100.0,
            "pacotes_enviados": PING_COUNT,
            "pacotes_recebidos": 0,
        }


def probe_device(device: dict) -> dict:
    metrics = ping_host_cross_platform(device["ip"])
    return {
        "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
        "ip": device["ip"],
        "mac": device["mac"],
        **metrics,
    }


def collect_data(dynamic_network: str) -> list[dict]:
    devices = arp_scan(dynamic_network)
    print(f"[+] {len(devices)} dispositivos encontrados na borda\n")

    with ThreadPoolExecutor(max_workers=WORKERS) as executor:
        results = list(executor.map(probe_device, devices))

    for device in results:
        latency = f"{device['latencia_ms']}ms" if device["latencia_ms"] is not None else "N/A"
        print(
            f"  [{device['status'].upper():<7}] {device['ip']:<15} "
            f"{device['mac']} | lat={latency:<8} perda={device['perda_pacotes_percentual']}%"
        )

    return results


def send_to_cloud(data: list[dict]) -> None:
    """Envia os dados para a API Spring Boot."""
    headers = {"Content-Type": "application/json"}
    if API_TOKEN:
        headers["Authorization"] = f"Bearer {API_TOKEN}"

    try:
        response = requests.post(API_URL, json=data, headers=headers, timeout=10)
        response.raise_for_status()
        print(f"\n[API] Sucesso! {len(data)} registros enviados. (HTTP {response.status_code})")
    except requests.exceptions.RequestException as exc:
        print(f"\n[API] Falha de comunicacao com a API: {exc}")
        print("[API] Os dados foram mantidos no backup local.")


def save_to_local_fallback(data: list[dict]) -> None:
    """Salva localmente caso a API esteja indisponivel."""
    DATA_DIR.mkdir(parents=True, exist_ok=True)
    with open(OUTPUT_FILE, "a", encoding="utf-8") as file:
        for item in data:
            file.write(json.dumps(item, ensure_ascii=False) + "\n")


if __name__ == "__main__":
    print("\n" + "=" * 50)
    print(" Agente de Monitoramento Edge-to-Cloud")
    print("=" * 50)

    network_cidr = get_dynamic_network()

    try:
        while True:
            payload = collect_data(network_cidr)
            send_to_cloud(payload)
            save_to_local_fallback(payload)

            print(f"\n[>] Aguardando {INTERVAL}s para o proximo ciclo... (Ctrl+C para encerrar)")
            time.sleep(INTERVAL)

    except KeyboardInterrupt:
        print("\n[!] Agente encerrado pelo usuario.")
