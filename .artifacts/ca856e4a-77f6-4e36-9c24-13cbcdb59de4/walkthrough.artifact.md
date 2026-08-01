# Walkthrough - Settings Screen for PC Configuration

Ubuntu PCのIPアドレス、MACアドレスなどの接続情報をアプリの設定画面から動的に変更できるようにしました。

## 実装の概要

1.  **設定画面の導入 (AndroidX Preference):**
    *   `SettingsActivity.kt`: 標準的な設定 UI を提供するアクティビティを追加しました。
    *   `preferences.xml`: IP アドレス、MAC アドレス、ポート、シャットダウントークンの入力項目を定義しました。
2.  **動的な設定読み込み:**
    *   `DeviceRepository.kt`: ハードコードを排除し、各通信処理の直前に `SharedPreferences` から最新の設定値を取得するように変更しました。
3.  **メイン画面の更新:**
    *   アクションバー（右上のメニュー）に設定アイコンを追加し、設定画面へ遷移できるようにしました。
4.  **各機能の連携:**
    *   Google アシスタント連携 (AppFunctions) やクイック設定タイル (Device Controls) からの操作時にも、最新の設定値が反映されるように修正しました。

## 完了した作業

- `libs.versions.toml` & `build.gradle.kts`: Preference ライブラリの追加。
- `preferences.xml`: 設定項目の定義。
- `SettingsActivity.kt`: 設定画面の実装。
- `DeviceRepository.kt`: 動的設定取得ロジックへのリファクタリング。
- `MainActivity.kt`: 設定メニューの追加。
- `PCControlService.kt` & `DeviceFunctions.kt`: Repository の変更（Context 渡し）に対応。

## 検証方法

1.  アプリを起動し、右上の設定アイコン（歯車）をタップします。
2.  設定画面で以下の情報を入力します：
    *   **PC IP Address**: PC の固定 IP（例: `192.168.1.50`）
    *   **PC MAC Address**: PC の MAC アドレス（例: `74:D4:35...`）
    *   **Shutdown Port**: デーモンが待機しているポート（例: `8888`）
    *   **Shutdown Token**: PC 側のデーモンに設定したトークン
3.  前の画面に戻り、ボタン操作やクイック設定タイルから PC が制御できることを確認してください。
4.  アプリを再起動しても設定が保持されていることを確認してください。

> [!TIP]
> IP アドレスや MAC アドレスを間違えると通信が失敗するため、入力後は「保存」などのボタンはなく、戻るだけで自動保存されます。
