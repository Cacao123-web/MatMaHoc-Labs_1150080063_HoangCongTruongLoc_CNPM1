from pathlib import Path
import logging
import time
import psutil

LOG = Path(__file__).with_name("system_monitor.log")
logging.basicConfig(filename=LOG, filemode="w", encoding="utf-8",
                    level=logging.INFO, format="%(asctime)s %(message)s")


def processes():
    names = []
    for proc in psutil.process_iter(["pid", "name"]):
        info = proc.info
        if info["name"]:
            names.append(f'{info["pid"]}:{info["name"]}')
        if len(names) == 5:
            break
    return ", ".join(names)


def sample(n):
    cpu = psutil.cpu_percent(interval=1)
    ram = psutil.virtual_memory().percent
    disk = psutil.disk_usage(LOG.anchor).percent
    net = psutil.net_io_counters()
    return (f"Sample {n} | CPU={cpu}% | Memory={ram}% | Disk={disk}%\n"
            f"Network: sent={net.bytes_sent} received={net.bytes_recv} bytes\n"
            f"Processes: {processes()}")


if __name__ == "__main__":
    for n in range(1, 4):
        text = sample(n)
        logging.info(text)
        print(text, flush=True)
        if n < 3:
            time.sleep(10)
    print("Saved:", LOG.name)
