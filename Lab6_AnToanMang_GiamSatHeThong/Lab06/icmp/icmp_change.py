from pathlib import Path
from scapy.all import IP, ICMP, Raw, rdpcap, wrpcap
from scapy.utils import checksum

src = Path(__file__).with_name("icmp_original.pcap")
dst = src.with_name("icmp_modified.pcap")
if src.exists():
    original = rdpcap(str(src), count=1)[0][IP]
    print("Source:", src.name)
else:
    original = IP(bytes(IP(src="127.0.0.1", dst="127.0.0.1") /
                        ICMP(type=8) / Raw(b"LAB6")))
    print("Source: offline (memory)")
if original.src != "127.0.0.1" or original.dst != "127.0.0.1" or original[ICMP].type != 8:
    raise ValueError("Expected a local Echo Request")

def describe(label, pkt):
    print(label, "payload:", bytes(pkt[ICMP].payload))
    print(f"IP len={pkt.len} IP checksum={pkt.chksum:#06x} ICMP checksum={pkt[ICMP].chksum:#06x}")

describe("Before", original)
modified = original.copy()
modified[ICMP].remove_payload()
modified[ICMP].add_payload(Raw(b"LAB6_MODIFIED"))
del modified.len, modified.chksum, modified[ICMP].chksum
modified = IP(bytes(modified))
describe("After", modified)
wrpcap(str(dst), modified)
saved = rdpcap(str(dst), count=1)[0][IP]
assert bytes(saved) == bytes(modified)
assert saved.len == len(bytes(saved))
assert checksum(bytes(saved)[:saved.ihl * 4]) == 0
assert checksum(bytes(saved[ICMP])) == 0
print("Verified:", dst.name, "| IP and ICMP checksums OK")
saved.show()
