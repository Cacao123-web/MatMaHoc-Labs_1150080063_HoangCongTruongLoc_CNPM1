from ipaddress import ip_address
from scapy.all import ARP, Ether, conf, srp


def get_vendor(mac):
    try:
        return conf.manufdb._get_manuf(mac)
    except (AttributeError, KeyError):
        return "Unknown"


def main():
    iface, my_ip, gateway = conf.route.route("0.0.0.0")
    card = conf.ifaces.dev_from_networkname(iface)

    print("Card mang:", card.name)
    print("IP may:", my_ip)
    print("Gateway:", gateway)

    if gateway == "0.0.0.0" or not ip_address(gateway).is_private:
        print("Gateway khong hop le.")
        return

    confirm = input("Mang rieng duoc phep? (y/N): ")
    if confirm.strip().lower() != "y":
        print("Da huy.")
        return

    packet = Ether(dst="ff:ff:ff:ff:ff:ff") / ARP(pdst=gateway)
    answered, _ = srp(packet, iface=card, timeout=3, verbose=False)

    if not answered:
        print("No ARP reply")
        return

    for _, reply in answered:
        if reply.psrc == gateway:
            print("IP:", reply.psrc)
            print("MAC:", reply.hwsrc)
            if input("Tra hang MAC? (y/N): ").lower() == "y":
                print("Vendor:", get_vendor(reply.hwsrc))
            break

if __name__ == "__main__":
    main()