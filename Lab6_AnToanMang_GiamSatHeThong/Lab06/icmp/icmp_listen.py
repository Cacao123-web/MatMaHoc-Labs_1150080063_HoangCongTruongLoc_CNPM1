from pathlib import Path
from scapy.all import IP, ICMP, conf, sniff, wrpcap

OUTPUT = Path(__file__).resolve().parent / "icmp_original.pcap"


def find_loopback():
    for card in conf.ifaces.values():
        if "npf_loopback" in card.network_name.lower():
            return card
        if card.name == "lo":
            return card
    raise RuntimeError("Khong tim thay Loopback")


def show_packet(packet):
    if IP in packet and ICMP in packet:
        ip = packet[IP]
        icmp = packet[ICMP]
        print(f"{ip.src} -> {ip.dst} Type={icmp.type} "
              f"ID={icmp.id} Seq={icmp.seq}", flush=True)


if __name__ == "__main__":
    loopback = find_loopback()
    OUTPUT.unlink(missing_ok=True)
    print("Interface:", loopback.name)
    packets = sniff(
        iface=loopback,
        filter="icmp and host 127.0.0.1",
        prn=show_packet, count=6, timeout=30,
        started_callback=lambda: print(
            "Waiting for local ping...", flush=True))
    requests = [p for p in packets if ICMP in p and p[ICMP].type == 8]
    if requests:
        wrpcap(str(OUTPUT), requests[0])
        print("Saved:", OUTPUT.name)
    else:
        print("No echo request captured")