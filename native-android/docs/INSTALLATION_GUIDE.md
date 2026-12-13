# Recipic Native Android — Windows Installation & Build Guide

This beginner-friendly guide walks through setting up, building, configuring, and installing the Recipic native Android application (`D:\ReciPic\resipic\native-android`) on Windows 10/11.

---

## 1. Prerequisites
1. **Android Studio** (Ladybug or newer) with:
   - **Android SDK Platform 35**
   - **Android SDK Build-Tools 35.x**
   - **Android SDK Platform-Tools (`adb`)**
2. **JDK 17** (Eclipse Temurin 17 or Android Studio's bundled JetBrains Runtime).
   > **Important:** Gradle 8.13 + AGP 8.10.1 require JDK 17 (do not use JDK 24/27).
3. **Node.js 20 LTS+** (required only to run the local Express AI backend in `D:\ReciPic\resipic\backend`).
4. **Physical Android Phone** (Android 8.0 / API 26 or higher) and a USB data cable.

---

## 2. Configure the Express AI Backend
All Gemini, YouTube, and Pixabay API keys live **only** in `D:\ReciPic\resipic\backend\.env` (never in the Android app).

1. Open PowerShell:
   ```powershell
   cd D:\ReciPic\resipic\backend
   npm install
   ```
2. Copy `.env.example` to `.env` and fill in your credentials:
   ```env
   PORT=4000
   GEMINI_API_KEY=your_gemini_key_here
   GEMINI_MODEL=gemini-3.5-flash-lite
   GEMINI_CHAT_MODEL=gemini-3.5-flash-lite
   YOUTUBE_API_KEY=your_youtube_data_api_v3_key_here
   # Optional: leave empty to use the Wikimedia Commons fallback
   PIXABAY_API_KEY=
   ```
3. Build and start the backend:
   ```powershell
   npm run build
   node dist/server.js
   ```
4. Find your PC's Wi-Fi IPv4 address (`ipconfig`) and verify health from PowerShell:
   ```powershell
   Invoke-RestMethod http://YOUR_LAN_IP:4000/api/health
   ```

---

## 3. Configure the Native Android Project
1. Copy `local.properties.example` to `local.properties` inside `D:\ReciPic\resipic\native-android\` (Android Studio creates `sdk.dir` automatically when you open the project):
   ```properties
   sdk.dir=C\:\\Users\\<YourUser>\\AppData\\Local\\Android\\Sdk
   RECIPIC_DEBUG_API_BASE_URL=http://YOUR_LAN_IP:4000
   ```
2. **For Release Builds (Production HTTPS Backend):**
   - Release builds prohibit cleartext `http://` traffic. Add your deployed HTTPS backend URL to `local.properties` (or pass `-PRECIPIC_RELEASE_API_BASE_URL=https://...`):
     ```properties
     RECIPIC_RELEASE_API_BASE_URL=https://your-deployed-recipic-backend.example.com
     ```
   - If you have not deployed a production HTTPS backend yet, leave `RECIPIC_RELEASE_API_BASE_URL` blank — local recipes, cooking mode, timer, themes, and preferences still work cleanly, and AI features display a clear configuration notice.
3. **For Signed Release APKs (Optional Local Keystore):**
   - Generate a release keystore once (keep it private and NEVER commit it to Git):
     ```powershell
     keytool -genkeypair -v -keystore D:\ReciPic\resipic\native-android\release-keystore.jks -alias recipic-release -keyalg RSA -keysize 2048 -validity 10000
     ```
   - Copy `keystore.properties.example` to `keystore.properties` (git-ignored) and fill in your keystore path, alias, and passwords.

---

## 4. Opening in Android Studio & Building the APK

### Option A — Android Studio
1. Click **Open** and select `D:\ReciPic\resipic\native-android`.
2. Verify **Settings → Build, Execution, Deployment → Build Tools → Gradle → Gradle JDK** is set to **JDK 17**.
3. Wait for Gradle Sync, then click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.

### Option B — Windows PowerShell (Command Line)
```powershell
cd D:\ReciPic\resipic\native-android
$env:JAVA_HOME = 'C:\Users\Administrator\.jdks\temurin-17'

# Compile & run all JVM unit tests
.\gradlew.bat :app:compileDebugKotlin :app:testDebugUnitTest --no-daemon

# Run Android Lint
.\gradlew.bat :app:lintDebug --no-daemon

# Build Debug APK (connects to local LAN Express backend)
.\gradlew.bat :app:assembleDebug --no-daemon

# Build Release APK (R8-minified, HTTPS-only; signed if keystore.properties is configured)
.\gradlew.bat :app:assembleRelease --no-daemon
```

**APK Output Locations:**
- Debug APK: `D:\ReciPic\resipic\native-android\app\build\outputs\apk\debug\app-debug.apk`
- Release APK: `D:\ReciPic\resipic\native-android\app\build\outputs\apk\release\app-release.apk` (when signed) or `app-release-unsigned.apk` (when `keystore.properties` is not configured)

---

## 5. Enable USB Debugging & Install via ADB
1. On your Android phone, open **Settings → About phone** and tap **Build number** (or **OS version** on Xiaomi/HyperOS) 7 times to unlock Developer Options.
2. Open **Settings → Additional settings → Developer options** and enable **USB debugging** (and **Install via USB** if shown).
3. Connect the phone via USB and tap **Allow** on the *"Allow USB debugging?"* prompt.
4. Verify the device is detected and install the APK (preserving existing app data with `-r`):
   ```powershell
   adb devices
   adb install -r D:\ReciPic\resipic\native-android\app\build\outputs\apk\debug\app-debug.apk
   adb shell am start -n com.recipic.app/.MainActivity
   ```

---

## 6. Troubleshooting Common Problems

| Problem | Cause | Fix |
|---|---|---|
| **Gradle fails with unsupported class file major version** | System `JAVA_HOME` points to JDK 21+ / 27 | Set `$env:JAVA_HOME` to JDK 17 before running `.\gradlew.bat`. |
| **Phone cannot reach `http://192.168.x.x:4000`** | Phone & PC on different Wi-Fi networks, or Windows Firewall blocking port 4000 | Connect both devices to the same Wi-Fi, confirm `node dist/server.js` is running, and allow inbound TCP port `4000` on Private networks in Windows Defender Firewall. |
| **Debug APK shows wrong backend IP after router reboot** | PC LAN IP changed | Update `RECIPIC_DEBUG_API_BASE_URL` in `local.properties` and rebuild `:app:assembleDebug`. |
| **`adb install` fails with `INSTALL_PARSE_FAILED_NO_CERTIFICATES`** | Installing an unsigned release APK (`app-release-unsigned.apk`) | Configure `keystore.properties` with your release keystore and run `.\gradlew.bat :app:assembleRelease`, or install `app-debug.apk` for local testing. |
| **`adb install` fails with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`** | Switching between debug-signed and release-signed APK with the same `com.recipic.app` package ID | Back up or uninstall the other variant (`adb uninstall com.recipic.app`) before switching signing keys. |
| **Release build rejects `RECIPIC_RELEASE_API_BASE_URL`** | URL starts with `http://` | Release builds enforce HTTPS-only networking; provide an `https://` backend URL. |
