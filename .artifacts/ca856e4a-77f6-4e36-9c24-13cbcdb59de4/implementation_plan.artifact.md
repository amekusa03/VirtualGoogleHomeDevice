# Implementation Plan - Settings Screen for PC Configuration

Ubuntu PCのIPアドレス、MACアドレス、ポート番号、トークンをアプリの設定画面から変更できるようにします。設定値は永続化され、アプリ再起動後も保持されます。

## User Review Required

> [!IMPORTANT]
> **設定の反映**:
> `DeviceRepository` は、シングルトンとして動作していますが、各操作（WOL送信、シャットダウン、監視）の直前に最新の設定値を `SharedPreferences` から読み込むように変更します。これにより、設定画面で値を変更した直後に操作に反映されます。

## Proposed Changes

### 1. Library Dependencies
設定画面を簡単に作成するために、AndroidX Preference ライブラリを導入します。

#### [MODIFY] [libs.versions.toml](file:///home/kusa/ドキュメント/AndroidStudioProjects/VirtualGoogleHomeDevice/gradle/libs.versions.toml)
- `androidx-preference-ktx` の追加。

#### [MODIFY] [build.gradle.kts](file:///home/kusa/ドキュメント/AndroidStudioProjects/VirtualGoogleHomeDevice/app/build.gradle.kts)
- `implementation(libs.androidx.preference.ktx)` の追加。

### 2. UI & Settings Implementation
設定画面（ActivityとFragment）を作成します。

#### [NEW] [SettingsActivity.kt](file:///home/kusa/ドキュメント/AndroidStudioProjects/VirtualGoogleHomeDevice/app/src/main/java/com/kusa/virtualgooglehomedevice/SettingsActivity.kt)
- 設定画面のホストアクティビティ。

#### [NEW] [preferences.xml](file:///home/kusa/ドキュメント/AndroidStudioProjects/VirtualGoogleHomeDevice/app/src/main/res/xml/preferences.xml)
- IPアドレス、MACアドレス、ポート、トークンの入力フィールドを定義。

#### [MODIFY] [activity_main.xml](file:///home/kusa/ドキュメント/AndroidStudioProjects/VirtualGoogleHomeDevice/app/src/main/res/layout/activity_main.xml)
- 右上に「設定」ボタン（アイコン）を追加。

#### [MODIFY] [MainActivity.kt](file:///home/kusa/ドキュメント/AndroidStudioProjects/VirtualGoogleHomeDevice/app/src/main/java/com/kusa/virtualgooglehomedevice/MainActivity.kt)
- 設定ボタンのクリックイベント（`SettingsActivity`への遷移）を実装。
- `DeviceRepository` への `Context` 注入（初期化）。

### 3. Logic Update
ハードコードされた値を削除し、永続化ストレージから取得するように変更します。

#### [MODIFY] [DeviceRepository.kt](file:///home/kusa/ドキュメント/AndroidStudioProjects/VirtualGoogleHomeDevice/app/src/main/java/com/kusa/virtualgooglehomedevice/DeviceRepository.kt)
- `PreferenceManager.getDefaultSharedPreferences(context)` を使用して値を取得するようにリファクタリング。
- 各メソッドの引数に `Context` を追加。

## Verification Plan

### Manual Verification
1. アプリを起動し、右上の設定アイコンから設定画面を開く。
2. 自身のPCのIP（例: `192.168.1.10`）とMAC（例: `AA:BB...`）を入力して戻る。
3. ログ（Logcat）で `DeviceRepository` が正しい値を使用していることを確認。
4. アプリを一度終了して再起動し、設定値が保持されていることを確認。
