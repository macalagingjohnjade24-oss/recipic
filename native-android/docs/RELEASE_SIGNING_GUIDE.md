# Recipic — Android Release Signing & Google Play App Signing Guide

Google Play requires every release Android App Bundle (`.aab`) uploaded to Play Console to be signed with a private **Upload Key**. Google Play App Signing then manages the permanent **App Signing Key** used to deliver verified APKs to end-user Android devices.

---

## 1. Security Rules (Non-Negotiable)

- **NEVER** commit `*.jks`, `*.keystore`, `*.p12`, `*.key`, `*.pem`, or `keystore.properties` to Git. (All of these patterns are already excluded in `.gitignore` and `native-android/.gitignore`.)
- **NEVER** place a keystore or passwords inside `native-android/release/`, `assets/`, `res/`, or source code.
- **ALWAYS** keep at least two offline/encrypted backups of your upload keystore file and password (e.g., encrypted password manager + offline USB/drive).
- Enroll in **Google Play App Signing** when creating your first Play Console release so Google can reset your upload key if it is ever lost.

---

## 2. Option A — Interactive Masked Keystore Script (Recommended)

A ready-to-use PowerShell helper is provided at `native-android/scripts/create-upload-keystore.ps1`:

1. Open PowerShell in `D:\ReciPic\resipic\native-android`.
2. Run:
   ```powershell
   .\scripts\create-upload-keystore.ps1
   ```
3. Follow the prompts:
   - Keystore location (defaults to `%USERPROFILE%\.recipic-signing\recipic-upload.jks`, safely outside the repository).
   - Key alias (defaults to `recipic-upload`).
   - Your real Distinguished Name (`CN`, `OU`, `O`, `L`, `ST`, `C`).
   - A strong password (12+ characters, entered with masked `Read-Host -AsSecureString`).
4. The script creates an RSA 2048-bit PKCS12 keystore valid for `10,000` days and writes git-ignored `native-android/keystore.properties` automatically without printing your password.

---

## 3. Option B — Manual `keytool` + `keystore.properties`

If you prefer creating the keystore manually:

```powershell
& 'C:\Users\Administrator\.jdks\temurin-17\bin\keytool.exe' -genkeypair -v `
  -storetype PKCS12 `
  -keystore "$env:USERPROFILE\.recipic-signing\recipic-upload.jks" `
  -alias recipic-upload `
  -keyalg RSA -keysize 2048 -validity 10000
```

Then create `D:\ReciPic\resipic\native-android\keystore.properties` (git-ignored):

```properties
storeFile=C:/Users/Administrator/.recipic-signing/recipic-upload.jks
storePassword=<YOUR_STORE_PASSWORD>
keyAlias=recipic-upload
keyPassword=<YOUR_KEY_PASSWORD>
```

Alternatively, supply CI/CD environment variables without a file on disk:
- `RECIPIC_KEYSTORE_FILE`
- `RECIPIC_KEYSTORE_PASSWORD`
- `RECIPIC_KEY_ALIAS`
- `RECIPIC_KEY_PASSWORD`

---

## 4. Build & Verify a Signed Release `.aab` and `.apk`

Once `keystore.properties` is configured and your production HTTPS backend is deployed:

```powershell
cd D:\ReciPic\resipic\native-android
$env:JAVA_HOME = 'C:\Users\Administrator\.jdks\temurin-17'

.\gradlew.bat :app:bundleRelease `
  -PRECIPIC_RELEASE_API_BASE_URL=https://YOUR_DEPLOYED_BACKEND `
  -PRECIPIC_PRIVACY_POLICY_URL=https://YOUR_PRIVACY_POLICY_URL `
  --no-daemon --max-workers=2

.\gradlew.bat :app:assembleRelease `
  -PRECIPIC_RELEASE_API_BASE_URL=https://YOUR_DEPLOYED_BACKEND `
  -PRECIPIC_PRIVACY_POLICY_URL=https://YOUR_PRIVACY_POLICY_URL `
  --no-daemon --max-workers=2
```

Verify signatures before uploading to Google Play Console:

```powershell
# Verify signed Android App Bundle (.aab)
& 'C:\Users\Administrator\.jdks\temurin-17\bin\jarsigner.exe' -verify -verbose -certs `
  app\build\outputs\bundle\release\app-release.aab

# Verify signed Release APK (.apk)
& 'C:\Users\Administrator\AppData\Local\Android\Sdk\build-tools\36.0.0\apksigner.bat' verify --verbose --print-certs `
  app\build\outputs\apk\release\app-release.apk
```

Expected signed output:
- `jarsigner`: `jar verified.`
- `apksigner`: `Verifies`, `Verified using v1/v2/v3 scheme: true`

---

## 5. Versioning Rules for Future Play Store Releases

Before every new upload to Google Play Console:
1. Increment `versionCode` by at least `+1` in `app/build.gradle.kts` (Play Console rejects duplicate or lower `versionCode`).
2. Update `versionName` using semantic versioning (e.g., `1.0.0` -> `1.0.1` -> `1.1.0`).
3. Recompute `SHA256SUMS.txt` for all release artifacts before archival.
