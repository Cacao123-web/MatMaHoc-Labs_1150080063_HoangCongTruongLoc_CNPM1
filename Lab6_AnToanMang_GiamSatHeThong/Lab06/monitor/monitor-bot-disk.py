from pathlib import Path
from datetime import datetime
import time
import psutil

for n in range(1, 4):
    cpu = psutil.cpu_percent(interval=1)
    ram = psutil.virtual_memory().percent
    text = f"Lab 6 | Sample {n}\nCPU: {cpu}%\nRAM: {ram}%"
    disk = psutil.disk_usage(Path.cwd().anchor).percent
    text += f"\nDisk: {disk}%"
    print(f"{datetime.now():%H:%M:%S} Local | {text}", flush=True)
    if n < 3:
        time.sleep(60)
