import socket
import tkinter as tk
from os import getenv

PORT = int(getenv("LAB6_PORT", "8080"))
HOST = "127.0.0.1"


def scan():
    output.delete("1.0", tk.END)
    for port in (80, 443, PORT):
        try:
            with socket.create_connection((HOST, port), timeout=3):
                status = "OPEN"
        except ConnectionRefusedError:
            status = "CLOSED (refused)"
        except OSError as error:
            status = f"UNKNOWN ({error})"
        output.insert(tk.END, f"{HOST}:{port} -> {status}\n")


if __name__ == "__main__":
    root = tk.Tk()
    root.title("Lab 6 - Port Scanner")
    tk.Button(root, text="Quet", command=scan, width=16).pack(pady=12)
    output = tk.Text(root, width=52, height=5, font=("Consolas", 12))
    output.pack(padx=16, pady=(0, 16))
    root.mainloop()
