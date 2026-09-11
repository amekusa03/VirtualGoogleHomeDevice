# VirtualGoogleHomeDevice

[English](README.md) | [日本語](README.ja.md)

A project to remotely control (wake and shut down) an Ubuntu PC from an Android smartphone.
Control is available via Google Assistant, Android Device Controls (Quick Settings tile), and the in-app UI.

## 🚀 Features

1. **Wake-on-LAN (WOL)**: Sends magic packets to wake up your PC from a powered-off state.
2. **TCP Shutdown**: Sends a secure token to a lightweight daemon running on your Ubuntu PC to safely shut down.
3. **Real-time Status Monitoring**: Uses Ping every 2 seconds to monitor PC power state (ON/OFF) and reflects it on the UI.
4. **Google Assistant Integration (AppFunctions)**: Control your PC via voice commands (e.g., "Turn on the light in [App Name]").
5. **Android Device Controls**: Add a quick-access power tile to your phone's Power Menu or Quick Settings panel.
*Note: "Turn on the light in [App Name]" is a virtual device action. In practice, it triggers the Ubuntu PC power action, and no physical Google Smart Home device is displayed.*

## 📦 Project Structure

- **app/**: Source code for the Android application.
- **ubuntu_shutdown_daemon.py**: Python daemon running on the Ubuntu PC to receive shutdown commands.

## 🛠️ Setup Guide

### 1. Ubuntu PC Setup

1. Copy `ubuntu_shutdown_daemon.py` to your Ubuntu PC.
2. Modify `SHUTDOWN_TOKEN` inside the script if needed.
3. Start the daemon (requires `sudo` privileges):
   ```bash
   sudo python3 ubuntu_shutdown_daemon.py
   ```
4. Enable **Wake-on-LAN (WOL)** in your PC's BIOS/UEFI settings.
5. It is recommended to configure `sudo shutdown` to run without a password prompt.

### 2. Android App Setup

1. Build and install the app on your Android smartphone.
2. Open the app and tap the **Settings** (gear icon) in the top-right toolbar.
3. Configure the following options (automatically saved upon navigating back):
   - **PC IP Address**: IP address of your Ubuntu PC.
   - **PC MAC Address**: MAC address of your Ubuntu PC's network adapter.
   - **Shutdown Port**: Port where the daemon is listening (Default: `8888`).
   - **Shutdown Token**: Token configured in `ubuntu_shutdown_daemon.py`.

## 📱 How to Use

### Adding Quick Settings Tile
1. Open your Android Quick Settings panel (or Power Menu).
2. Edit "Device Controls" and find the "Ubuntu PC" tile to add it.
3. Simply tap the tile to toggle PC power ON/OFF.

### Google Assistant
Say commands such as "Turn on the light in [App Name]" or "Turn off the light in [App Name]" to Google Assistant.
*Note: Depending on Google app indexing, it may take some time before voice actions are recognized for the first time.*

## 📝 Tech Stack
- **Language**: Kotlin
- **Framework**: Android SDK (Target 36, Compile 37)
- **Libraries**: AppFunctions (alpha10), AndroidX Preference, Coroutines Flow
- **Protocols**: WOL (UDP Port 9), TCP (Custom Port)
