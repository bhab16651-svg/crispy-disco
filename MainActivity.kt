
# 1. أنشئ مجلد المشروع
mkdir -p ~/bahaa_owner_android && cd ~/bahaa_owner_android

# 2. انسخ الكود أدناه في ملف يسمى: generate_project.sh
cat > generate_project.sh << 'EOF_GENERATE_SCRIPT'
#!/usr/bin/env bash
# BAHAA OWNER — Full Project Generator
# Run: chmod +x generate_project.sh && ./generate_project.sh
# Creates ENTIRE project structure in current directory.

set -euo pipefail

echo "🔧 Generating BAHAA OWNER Android Project..."

# ============================================================
# HELPER: Write file with directory creation
# ============================================================
write_file() {
    local path="\$1"
    shift
    mkdir -p "\$(dirname "$path")"
    cat > "$path" << 'EOF_FILE_CONTENT'
$@
EOF_FILE_CONTENT
}

# ============================================================
# 1. ROOT CONFIG FILES
# ============================================================

write_file "pubspec.yaml" '
name: bahaa_owner
description: "BAHAA SMART CAR AI — Owner App"
version: 1.0.0+1
publish_to: "none"

environment:
  sdk: ">=3.4.0 <4.0.0"

dependencies:
  flutter:
    sdk: flutter
  flutter_localizations:
    sdk: flutter
  # Core
  freezed_annotation: ^2.4.1
  json_annotation: ^4.8.1
  riverpod_annotation: ^2.3.3
  get_it: ^7.6.4
  equatable: ^2.0.5
  result_dart: ^1.0.0
  # Database (Offline-First)
  drift: ^2.18.0
  sqlite3_flutter_libs: ^0.5.18
  path_provider: ^2.1.2
  path: ^1.8.3
  # Network & Sync
  dio: ^5.4.0
  pretty_dio_logger: ^1.3.1
  mqtt_client: ^10.3.0
  connectivity_plus: ^5.0.2
  # Bluetooth Low Energy
  flutter_blue_plus: ^1.31.0
  permission_handler: ^11.0.1
  # Security & Crypto
  flutter_secure_storage: ^9.0.0
  pointycastle: ^3.7.3
  jose: ^0.7.0
  asn1lib: ^1.1.0
  # Localization
  intl: ^0.19.0
  flutter_gen_runner: ^5.3.1
  # UI
  go_router: ^13.2.0
  flutter_svg: ^2.0.9
  cached_network_image: ^3.3.0
  shimmer: ^3.0.0
  flutter_animate: ^4.3.0
  lottie: ^3.1.0
  # Background / Platform
  flutter_background_service: ^5.0.5
  flutter_background_service_android: ^6.2.0
  android_intent_plus: ^5.2.0
  package_info_plus: ^4.2.0
  device_info_plus: ^9.1.0
  # Voice AI
  speech_to_text: ^6.6.0
  flutter_tts: ^3.8.5
  # Logging
  logger: ^2.2.0

dev_dependencies:
  flutter_test:
    sdk: flutter
  flutter_lints: ^3.0.0
  build_runner: ^2.4.7
  freezed: ^2.4.5
  json_serializable: ^6.7.1
  riverpod_generator: ^2.3.9
  drift_dev: ^2.18.0
  flutter_gen: ^5.3.1
  integration_test:
    sdk: flutter

flutter:
  uses-material-design: true
  generate: true
  assets:
    - assets/fonts/
    - assets/images/
    - assets/certs/
  fonts:
    - family: Cairo
      fonts:
        - asset: assets/fonts/Cairo-Regular.ttf
        - asset: assets/fonts/Cairo-Medium.ttf
          weight: 500
        - asset: assets/fonts/Cairo-SemiBold.ttf
          weight: 600
        - asset: assets/fonts/Cairo-Bold.ttf
          weight: 700
    - family: Tajawal
      fonts:
        - asset: assets/fonts/Tajawal-Regular.ttf
        - asset: assets/fonts/Tajawal-Medium.ttf
          weight: 500
        - asset: assets/fonts/Tajawal-Bold.ttf
          weight: 700
'

write_file "analysis_options.yaml" '
include: package:flutter_lints/flutter.yaml
linter:
  rules:
    - always_declare_return_types
    - avoid_print
    - prefer_const_constructors
    - prefer_final_locals
    - sort_child_properties_last
    - unawaited_futures
analyzer:
  exclude:
    - "**/*.g.dart"
    - "**/*.freezed.dart"
    - "**/*.gr.dart"
    - "lib/l10n/**"
'

write_file "melos.yaml" '
name: bahaa_owner
repository: https://github.com/bahaa-ai/bahaa_owner
packages:
  - lib/**
  - packages/**
command:
  generate:
    description: Run code generation (build_runner)
    run: dart run build_runner build --delete-conflicting-outputs
  analyze:
    description: Analyze all packages
    run: flutter analyze
  test:
    description: Run all tests
    run: flutter test --coverage
'

write_file "build_apk.sh" '#!/usr/bin/env bash
# ./build_apk.sh [debug|release|profile] [--split-per-abi] [--install]
set -euo pipefail
BUILD_MODE="${1:-release}"
SPLIT_ABI="${2:-}"
INSTALL_FLAG="${3:-}"
FLUTTER_CHANNEL="stable"

echo "🔧 BAHAA OWNER — Android APK Builder"
echo "Mode: $BUILD_MODE | Split ABI: ${SPLIT_ABI:-false} | Install: ${INSTALL_FLAG:-false}"

if ! command -v flutter &> /dev/null; then
  echo "❌ Flutter not in PATH. Install Flutter $FLUTTER_CHANNEL first."
  exit 1
fi
flutter --version

echo "🔄 Generating code..."
dart run build_runner build --delete-conflicting-outputs

if [ ! -f "assets/fonts/Cairo-Regular.ttf" ]; then
  echo "⬇️ Downloading fonts..."
  mkdir -p assets/fonts
  curl -L "https://github.com/google/fonts/raw/main/ofl/cairo/Cairo%5Bwght%5D.ttf" -o assets/fonts/Cairo-Regular.ttf 2>/dev/null || echo "⚠️ Download failed, add fonts manually."
  # Add other weights manually if needed
fi

flutter clean
flutter pub get

if [ "$BUILD_MODE" = "debug" ]; then
  DEBUG_KEYSTORE="$HOME/.android/debug.keystore"
  if [ ! -f "$DEBUG_KEYSTORE" ]; then
    echo "🔐 Generating debug keystore..."
    keytool -genkey -v -keystore "$DEBUG_KEYSTORE" -storepass android -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US" 2>/dev/null || true
  fi
fi

BUILD_CMD="flutter build apk --$BUILD_MODE"
if [ -n "$SPLIT_ABI" ]; then
  BUILD_CMD+=" --split-per-abi"
fi

echo "🚀 Running: $BUILD_CMD"
eval "$BUILD_CMD"

APK_DIR="build/app/outputs/flutter-apk"
echo "✅ Build Complete. Outputs:"
ls -lh "$APK_DIR"/*.apk 2>/dev/null || echo "No APKs found in $APK_DIR"

if [ "$INSTALL_FLAG" = "--install" ]; then
  echo "📲 Installing to connected device..."
  adb install -r "$APK_DIR"/app-"$BUILD_MODE".apk 2>/dev/null || adb install -r "$APK_DIR"/app-"$BUILD_MODE"-arm64-v8a.apk 2>/dev/null || echo "Install failed."
fi

echo "🎉 Done."
'

chmod +x build_apk.sh

write_file ".github/workflows/build_apk.yml" '
name: Build Android APK / AAB

on:
  push:
    branches: [main, develop]
    tags: ["v*"]
  pull_request:
    branches: [main]
  workflow_dispatch:
    inputs:
      build_type:
        description: "Build type"
        required: true
        default: "release"
        type: choice
        options: [release, debug, profile]

jobs:
  build:
    name: Build API${{ matrix.api_level }} - ${{ github.event.inputs.build_type || "release" }}
    runs-on: ubuntu-latest
    timeout-minutes: 45
    strategy:
      matrix:
        api_level: [28, 34]
    steps:
      - name: Checkout
        uses: actions/checkout@v4
        with:
          fetch-depth: 0

      - name: Setup Flutter
        uses: subosito/flutter-action@v2
        with:
          flutter-version: "3.22.0"
          channel: "stable"
          cache: true

      - name: Setup Java 17
        uses: actions/setup-java@v4
        with:
          distribution: "temurin"
          java-version: "17"
          cache: "gradle"

      - name: Decode Keystore (Release Only)
        if: github.event.inputs.build_type == "release" || (github.event_name == "push" && startsWith(github.ref, "refs/tags/v"))
        env:
          KEYSTORE_BASE64: ${{ secrets.KEYSTORE_BASE64 }}
          KEYSTORE_PASSWORD: ${{ secrets.KEYSTORE_PASSWORD }}
          KEY_ALIAS: ${{ secrets.KEY_ALIAS }}
          KEY_PASSWORD: ${{ secrets.KEY_PASSWORD }}
        run: |
          echo "$KEYSTORE_BASE64" | base64 -d > android/app/release/keystore.jks
          cat > android/keystore.properties <<EOF
          storeFile=release/keystore.jks
          storePassword=$KEYSTORE_PASSWORD
          keyAlias=$KEY_ALIAS
          keyPassword=$KEY_PASSWORD
          EOF

      - name: Install Dependencies & Generate Code
        run: |
          flutter pub get
          dart run build_runner build --delete-conflicting-outputs

      - name: Run Tests
        run: flutter test --coverage

      - name: Build APK
        id: build_apk
        run: |
          MODE="${{ github.event.inputs.build_type || "release" }}"
          ./build_apk.sh "$MODE" --split-per-abi
          echo "apk_dir=build/app/outputs/flutter-apk" >> $GITHUB_OUTPUT

      - name: Build AAB (Release Only)
        if: github.event.inputs.build_type == "release" || (github.event_name == "push" && startsWith(github.ref, "refs/tags/v"))
        run: |
          flutter build appbundle --release
          echo "aab_path=build/app/outputs/bundle/release/app-release.aab" >> $GITHUB_OUTPUT

      - name: Upload Artifacts (APKs)
        uses: actions/upload-artifact@v4
        with:
          name: app-apks-${{ matrix.api_level }}-${{ github.event.inputs.build_type || "release" }}
          path: build/app/outputs/flutter-apk/*.apk
          retention-days: 30

      - name: Upload Artifact (AAB)
        if: github.event.inputs.build_type == "release" || (github.event_name == "push" && startsWith(github.ref, "refs/tags/v"))
        uses: actions/upload-artifact@v4
        with:
          name: app-aab-release
          path: build/app/outputs/bundle/release/app-release.aab
          retention-days: 90

      - name: Create Release (On Tag)
        if: github.event_name == "push" && startsWith(github.ref, "refs/tags/v")
        uses: softprops/action-gh-release@v1
        with:
          files: |
            build/app/outputs/flutter-apk/*.apk
            build/app/outputs/bundle/release/app-release.aab
          generate_release_notes: true
        env:
          GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
'

write_file "README.md" '# BAHAA OWNER — Android App

## Build & Run
```bash
./build_apk.sh debug --install   # Dev build on connected device
./build_apk.sh release --split-per-abi  # Production APKs (arm64, armv7)
compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}
kotlinOptions { jvmTarget = "17" }

defaultConfig {
    applicationId = "com.bahaa.owner"
    minSdk = 24
    targetSdk = 34
    versionCode = 1
    versionName = "1.0.0"
    multiDexEnabled = true
    vectorDrawables.useSupportLibrary = true
    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
}

signingConfigs {
    create("release") {
        val keystorePropertiesFile = rootProject.file("keystore.properties")
        val keystoreProperties = java.util.Properties()
        if (keystorePropertiesFile.exists()) {
            keystoreProperties.load(java.io.FileInputStream(keystorePropertiesFile))
            storeFile = file(keystoreProperties["storeFile"] as String)
            storePassword = keystoreProperties["storePassword"] as String
            keyAlias = keystoreProperties["keyAlias"] as String
            keyPassword = keystoreProperties["keyPassword"] as String
        }
    }
}

buildTypes {
    getByName("debug") {
        isDebuggable = true
        applicationIdSuffix = ".debug"
        versionNameSuffix = "-debug"
        matchingFallbacks = listOf("release")
    }
    getByName("release") {
        isMinifyEnabled = true
        isShrinkResources = true
        proguardFiles(
            getDefaultProguardFile("proguard-android-optimize.txt"),
            "proguard-rules.pro"
        )
        signingConfig = signingConfigs.getByName("release")
    }
}

buildFeatures { viewBinding = true }

packagingOptions {
    resources.excludes.add("META-INF/*.kotlin_module")
    jniLibs.pickFirsts.add("lib/arm64-v8a/libsqlite3.so")
    jniLibs.pickFirsts.add("lib/armeabi-v7a/libsqlite3.so")
}
<!-- Permissions -->
<uses-permission android:name="android.permission.BLUETOOTH" />
<uses-permission android:name="android.permission.BLUETOOTH_ADMIN" />
<uses-permission android:name="android.permission.BLUETOOTH_CONNECT" />
<uses-permission android:name="android.permission.BLUETOOTH_SCAN" />
<uses-permission android:name="android.permission.BLUETOOTH_ADVERTISE" />
<uses-feature android:name="android.hardware.bluetooth_le" android:required="true" />

<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />
<uses-permission android:name="android.permission.CHANGE_WIFI_STATE" />

<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_BACKGROUND_LOCATION" />

<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_DATA_SYNC" />
<uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
<uses-permission android:name="android.permission.WAKE_LOCK" />
<uses-permission android:name="android.permission.SCHEDULE_EXACT_ALARM" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.VIBRATE" />

<uses-permission android:name="android.permission.USE_BIOMETRIC" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-feature android:name="android.hardware.camera" android:required="false" />
<uses-feature android:name="android.hardware.camera.autofocus" android:required="false" />

<uses-permission android:name="android.permission.RECORD_AUDIO" />

<application
    android:name=".BahaaApplication"
    android:label="@string/app_name"
    android:icon="@mipmap/ic_launcher"
    android:roundIcon="@mipmap/ic_launcher_round"
    android:theme="@style/Theme.BahaaOwner"
    android:usesCleartextTraffic="false"
    android:networkSecurityConfig="@xml/network_security_config"
    android:allowBackup="false"
    android:fullBackupContent="@xml/backup_rules"
    android:dataExtractionRules="@xml/data_extraction_rules"
    tools:replace="android:label,android:theme,android:allowBackup"
    tools:targetApi="31">

    <activity
        android:name=".MainActivity"
        android:exported="true"
        android:launchMode="singleTop"
        android:theme="@style/LaunchTheme"
        android:configChanges="orientation|keyboardHidden|keyboard|screenSize|smallestScreenSize|locale|layoutDirection|fontScale|screenLayout|density|uiMode"
        android:hardwareAccelerated="true"
        android:windowSoftInputMode="adjustResize">
        <meta-data
            android:name="io.flutter.embedding.android.NormalTheme"
            android:resource="@style/Theme.BahaaOwner" />
        <intent-filter>
            <action android:name="android.intent.action.MAIN" />
            <category android:name="android.intent.category.LAUNCHER" />
        </intent-filter>
        <intent-filter android:autoVerify="true">
            <action android:name="android.intent.action.VIEW" />
            <category android:name="android.intent.category.DEFAULT" />
            <category android:name="android.intent.category.BROWSABLE" />
            <data android:scheme="https" android:host="app.bahaa.ai" />
            <data android:scheme="bahaa" android:host="vehicle" />
        </intent-filter>
    </activity>

    <meta-data android:name="flutterEmbedding" android:value="2" />

    <service
        android:name=".fcm.BahaaFirebaseMessagingService"
        android:exported="false">
        <intent-filter>
            <action android:name="com.google.firebase.MESSAGING_EVENT" />
        </intent-filter>
    </service>

    <service
        android:name="io.flutter.plugins.flutterbackgroundservice.BackgroundService"
        android:foregroundServiceType="connectedDevice|dataSync"
        android:exported="false" />

    <receiver
        android:name=".BootReceiver"
        android:exported="true"
        android:enabled="true">
        <intent-filter>
            <action android:name="android.intent.action.BOOT_COMPLETED" />
            <action android:name="android.intent.action.QUICKBOOT_POWERON" />
        </intent-filter>
    </receiver>

    <provider
        android:name="androidx.core.content.FileProvider"
        android:authorities="${applicationId}.fileprovider"
        android:exported="false"
        android:grantUriPermissions="true">
        <meta-data
            android:name="android.support.FILE_PROVIDER_PATHS"
            android:resource="@xml/file_paths" />
    </provider>
</application>

<queries>
    <intent>
        <action android:name="android.intent.action.VIEW" />
        <data android:scheme="https" />
    </intent>
    <intent>
        <action android:name="android.media.action.IMAGE_CAPTURE" />
    </intent>
</queries>
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    // Handle FCM token refresh
    FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
        if (task.isSuccessful) {
            val token = task.result
            // Send token to Dart via MethodChannel if needed
        }
    }
}override fun onMessageReceived(message: RemoteMessage) {
    super.onMessageReceived(message)
    // Handle data messages when app is in foreground/background
    showNotification(message.data["title"] ?: "BAHAA", message.data["body"] ?: "New event")
}

private fun showNotification(title: String, body: String) {
    val channelId = "bahaa_alerts"
    val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(channelId, "BAHAA Alerts", NotificationManager.IMPORTANCE_HIGH)
        channel.description = "Security, Battery, RainGuard alerts"
        notificationManager.createNotificationChannel(channel)
    }

    val notification = NotificationCompat.Builder(this, channelId)
        .setSmallIcon(R.drawable.ic_notification) // Ensure this exists in res/drawable
        .setContentTitle(title)
        .setContentText(body)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_ALARM)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(System.currentTimeMillis().toInt(), notification)
}<domain-config cleartextTrafficPermitted="true">
    <domain includeSubdomains="false">10.0.2.2</domain>
    <domain includeSubdomains="false">192.168.1.0/24</domain>
    <domain includeSubdomains="false">172.16.0.0/12</domain>
    <domain includeSubdomains="false">10.0.0.0/8</domain>
    <trust-anchors>
        <certificates src="@raw/dev_ca_cert" />
        <certificates src="system" />
    </trust-anchors>
</domain-config>

<base-config cleartextTrafficPermitted="false">
    <trust-anchors>
        <certificates src="system" />
    </trust-anchors>
</base-config>
<style name="LaunchTheme" parent="Theme.BahaaOwner">
    <item name="android:windowBackground">@drawable/splash_screen</item>
</style>


