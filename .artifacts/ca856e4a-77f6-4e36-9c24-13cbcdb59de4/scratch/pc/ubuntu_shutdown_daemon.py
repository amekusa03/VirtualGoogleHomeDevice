import socket
import os
import sys

# Configuration
LISTEN_IP = "0.0.0.0"
LISTEN_PORT = 8888
SHUTDOWN_TOKEN = "MY_SECRET_SHUTDOWN_TOKEN_123"

def main():
    with socket.socket(socket.AF_INET, socket.SOCK_STREAM) as s:
        s.bind((LISTEN_IP, LISTEN_PORT))
        s.listen(1)
        print(f"Shutdown daemon listening on port {LISTEN_PORT}...")

        while True:
            conn, addr = s.accept()
            with conn:
                print(f"Connection from {addr}")
                data = conn.recv(1024).decode('utf-8').strip()
                if data == SHUTDOWN_TOKEN:
                    print("Valid token received. Shutting down...")
                    conn.sendall(b"OK")
                    # Note: Needs sudo to execute shutdown
                    os.system("sudo shutdown -h now")
                else:
                    print(f"Invalid token: {data}")
                    conn.sendall(b"UNAUTHORIZED")

if __name__ == "__main__":
    if os.geteuid() != 0:
        print("Warning: This script should be run as root (or with sudo) to execute shutdown commands.")
    main()
