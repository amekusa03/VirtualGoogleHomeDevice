# VirtualGoogleHomeDevice

[English](README.md) | [日本語](README.ja.md)

Androidスマートフォンから Ubuntu PC の電源をリモート制御（起動・終了）するためのプロジェクトです。
Google アシスタント、Android デバイスコントロール（クイック設定タイル）、およびアプリ内 UI から操作が可能です。

## 🚀 主な機能

1. **Wake-on-LAN (WOL)**: マジックパケットを送信して、シャットダウン状態の PC を起動します。
2. **TCP Shutdown**: PC 側で動作するデーモンにトークンを送信し、安全にシャットダウンを実行します。
3. **リアルタイム死活監視**: Ping を使用して PC の起動状態（ON/OFF）を 2 秒周期で監視し、UI に反映します。
4. **Google アシスタント連携 (AppFunctions)**: 音声操作（例：「[アプリ名] でライトをつけて」）で PC を制御できます。
5. **Android デバイスコントロール**: スマホの電源メニューやクイック設定パネルに操作タイルを追加できます。
※「[アプリ名] でライトをつけて」は仮想的な機能です。実際には Ubuntu を起動する機能であり、Google スマートホームデバイスは表示されません。

## 📦 プロジェクト構成

- **app/**: Android アプリケーションのソースコード。
- **ubuntu_shutdown_daemon.py**: Ubuntu PC 側で実行するシャットダウン待ち受け用デーモン。

## 🛠️ セットアップ手順

### 1. Ubuntu PC の設定

1. `ubuntu_shutdown_daemon.py` を PC にコピーします。
2. スクリプト内の `SHUTDOWN_TOKEN` を必要に応じて変更します。
3. デーモンを起動します（`sudo` 権限が必要です）:
   ```bash
   sudo python3 ubuntu_shutdown_daemon.py
   ```
4. PC の BIOS/UEFI 設定で **Wake-on-LAN (WOL)** を有効にしてください。
5. `sudo shutdown` コマンドをパスワードなしで実行できるように設定することを推奨します。

### 2. Android アプリの設定

1. アプリをビルドしてスマートフォンにインストールします。
2. アプリを起動し、右上の **Settings**（歯車アイコン）をタップします。
3. 以下の情報を入力してください（戻るだけで保存されます）:
   - **PC IP Address**: Ubuntu PC の IP アドレス。
   - **PC MAC Address**: Ubuntu PC のネットワークアダプタの MAC アドレス。
   - **Shutdown Port**: デーモンが待機しているポート（デフォルト: 8888）。
   - **Shutdown Token**: `ubuntu_shutdown_daemon.py` に設定したトークン。

## 📱 使いかた

### クイック設定タイルの追加
1. Android のクイック設定パネル（または電源メニュー）を開きます。
2. 「デバイス コントロール」の編集画面から「Ubuntu PC」タイルを探して追加します。
3. タイルをタップするだけで PC の ON/OFF が可能です。

### Google アシスタント
Google アシスタントに向かって「[アプリ名] でライトをつけて」や「[アプリ名] でライトを消して」と話しかけてください。
※Google アプリ側の認識状況により、初回反応までに時間がかかる場合があります。

## 📝 技術スタック
- **Language**: Kotlin
- **Framework**: Android SDK (Target 36, Compile 37)
- **Library**: AppFunctions (alpha10), AndroidX Preference, Coroutines Flow
- **Protocol**: WOL (UDP Port 9), TCP (Custom Port)
