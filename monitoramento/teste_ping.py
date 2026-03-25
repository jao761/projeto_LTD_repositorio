from datetime import datetime
from pathlib import Path
import json
import re
import subprocess
import time

from scapy.all import ARP, Ether, srp

# ============================
# CONFIG
# ============================

BASE_DIR = Path(__file__).resolve().parent.parent
DATA_DIR = BASE_DIR / "dados"
OUTPUT_FILE = DATA_DIR / "monitoramento.json"
NETWORK = "192.168.15.0/24"

# ============================
# ARP SCAN (SCAPY)
# ============================

def arp_scan():
    print("[*] Escaneando rede (Scapy)...")

    arp = ARP(pdst=NETWORK)
    ether = Ether(dst="ff:ff:ff:ff:ff:ff")
    packet = ether / arp

    result = srp(packet, timeout=2, verbose=0)[0]

    devices = []

    for sent, received in result:
        devices.append({
            "ip": received.psrc,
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
            media = sum(tempos) / len(tempos)
            return round(media)
        else:
            return None
       
    except (subprocess.CalledProcessError, TimeoutError, OSError):
        return None

# ============================
# COLETA
# ============================

def collect_data():
    devices = arp_scan()

    print(f"[+] {len(devices)} dispositivos encontrados\n")

    results = []

    for device in devices:
        ip = device["ip"]
        mac = device["mac"]

        print(f"[>] {ip} ({mac})")

        ping_time = ping_host(ip)
        status = "online" if ping_time else "offline"

        data = {
            "timestamp": datetime.now().strftime("%Y-%m-%d %H:%M:%S"),
            "ip": ip,
            "mac": mac,
            "status": status,
            "ping_ms": ping_time
        }

        results.append(data)

    return results

# ============================
# SAVE JSON
#=============================

def save_to_json(data, filename=OUTPUT_FILE):
    DATA_DIR.mkdir(parents=True, exist_ok=True)
    with open(filename, "a", encoding="utf-8") as f:
        for item in data:
            f.write(json.dumps(item, ensure_ascii=False) + "\n")

# ============================
# LOOP
# ============================

if __name__ == "__main__":
    try: 
        while True:
            print("\n=========================")
            print(" Monitoramento de Rede")
            print("=========================\n")

            data = collect_data()

            for d in data:
                print(d)

            save_to_json(data)
            print("Salvo no json")

            time.sleep(100)

    except KeyboardInterrupt:
        print("\n[Alerta !] monitoramento interrompido pelo ususario")
