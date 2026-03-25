from concurrent.futures import ThreadPoolExecutor
from datetime import datetime
from pathlib import Path
import json
import re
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
NETWORK = "192.168.15.0/24"
API_URL = "http://localhost:8080/api/metrics"
INTERVAL = 100  # segundos entre ciclos

# ============================
# ARP SCAN (SCAPY)
# ============================

def arp_scan():
    print("[*] Escaneando rede (Scapy)...")

    arp    = ARP(pdst=NETWORK)
    ether  = Ether(dst="ff:ff:ff:ff:ff:ff")
    packet = ether / arp

    result = srp(packet, timeout=2, verbose=0)[0]

    devices = []
    for sent, received in result:
        devices.append({
            "ip":  received.psrc,
            "mac": received.hwsrc
        })

    return devices

# ============================
# PING
# ============================

def ping_host(ip):
    try:
        output = subprocess.check_output(
            ["ping", "-n", "3", "-w", "1000", ip],
            stderr=subprocess.DEVNULL
        ).decode(errors="ignore")

        matches = re.findall(r"tempo[=<]\s*(\d+)", output.lower())

        if matches:
            tempos = [int(t) for t in matches]
            return round(sum(tempos) / len(tempos))
        return None

    except (subprocess.CalledProcessError, TimeoutError, OSError):
        return None

# ============================
# COLETA (paralela)
# ============================

def probe_device(device):
    """Faz o ping de um device e monta o dicionário de métrica."""
    ip       = device["ip"]
    mac      = device["mac"]
    ping_ms  = ping_host(ip)
    status   = "online" if ping_ms is not None else "offline"

    return {
        "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
        "ip":        ip,
        "mac":       mac,
        "status":    status,
        "ping_ms":   ping_ms
    }

def collect_data():
    devices = arp_scan()
    print(f"[+] {len(devices)} dispositivos encontrados\n")

    # Pings em paralelo: 20 hosts em ~1s em vez de ~20s
    with ThreadPoolExecutor(max_workers=50) as executor:
        results = list(executor.map(probe_device, devices))

    for d in results:
        ping_info = f"{d['ping_ms']} ms" if d["ping_ms"] else "sem resposta"
        print(f"  [{d['status'].upper():<7}] {d['ip']:<16} {d['mac']}  {ping_info}")

    return results

# ============================
# ENVIO PARA A API (batch)
# ============================

def send_to_api(data: list):
    """
    Envia todas as métricas do ciclo de uma vez via POST /api/metrics/batch.
    Mais eficiente do que uma requisição por dispositivo.
    """
    try:
        response = requests.post(
            f"{API_URL}/batch",
            json=data,
            timeout=5
        )
        response.raise_for_status()
        result = response.json()
        print(f"[API] Enviados {result.get('quantidade', '?')} registros → HTTP {response.status_code}")

    except requests.exceptions.ConnectionError:
        print("[API] ERRO: API indisponível. Verifique se o Spring Boot está rodando.")
    except requests.exceptions.Timeout:
        print("[API] ERRO: Timeout ao conectar na API.")
    except requests.exceptions.HTTPError as e:
        print(f"[API] ERRO HTTP: {e}")

# ============================
# SAVE LOCAL JSON (fallback)
# ============================

def save_to_json(data, filename=OUTPUT_FILE):
    """Salva localmente como fallback caso a API esteja fora."""
    DATA_DIR.mkdir(parents=True, exist_ok=True)
    with open(filename, "a", encoding="utf-8") as f:
        for item in data:
            f.write(json.dumps(item, ensure_ascii=False) + "\n")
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

            # Tenta enviar para a API
            send_to_api(data)

            # Salva local sempre (histórico de segurança)
            save_to_json(data)

            print(f"\n[>] Próximo ciclo em {INTERVAL}s  (Ctrl+C para encerrar)\n")
            time.sleep(INTERVAL)

    except KeyboardInterrupt:
        print("\n[!] Monitoramento encerrado pelo usuário.")
