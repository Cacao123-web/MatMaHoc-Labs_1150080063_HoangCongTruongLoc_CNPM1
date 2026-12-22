from os import getenv
from scapy.all import IP, TCP, conf, sniff

PORT = int(getenv("LAB6_PORT", "8080"))


def find_loopback():
    for card in conf.ifaces.values():
        if "npf_loopback" in card.network_name.lower():
            return card
        if card.name == "lo":
            return card
    raise RuntimeError("Khong tim thay Loopback")


def show_packet(packet):
    if IP in packet and TCP in packet:
        ip = packet[IP]
        tcp = packet[TCP]
        print(f"{ip.src}:{tcp.sport} -> {ip.dst}:{tcp.dport} "
              f"Flags={tcp.flags} Len={len(packet)}", flush=True)


if __name__ == "__main__":
    loopback = find_loopback()
    print("Interface:", loopback.name)
    sniff(iface=loopback,
          filter=f"tcp and host 127.0.0.1 and port {PORT}",
          prn=show_packet, store=False,
          count=20, timeout=30,
          started_callback=lambda: print(
              f"Listening for local TCP {PORT} (30 seconds)...", flush=True))