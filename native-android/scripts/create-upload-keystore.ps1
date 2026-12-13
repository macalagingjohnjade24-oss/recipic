<#
.SYNOPSIS
    Interactively creates a private Android Play App Signing upload keystore for Recipic
    without echoing passwords or storing secrets inside Git-tracked files.

.DESCRIPTION
    - Checks whether an existing upload keystore or keystore.properties already exists before overwriting.
    - Prompts interactively using masked input (Read-Host -AsSecureString) for store/key passwords and certificate identity.
    - Generates an RSA 2048-bit PKCS12 (.jks) upload keystore valid for 10,000 days (Google Play recommended).
    - Writes git-ignored native-android/keystore.properties referencing the keystore.
    - NEVER prints passwords to the console or writes secrets into release/ or source files.
#>

$ErrorActionPreference = 'Stop'

$nativeRoot = Split-Path -Parent $PSScriptRoot
$defaultKeystoreDir = Join-Path $env:USERPROFILE '.recipic-signing'
$defaultKeystorePath = Join-Path $defaultKeystoreDir 'recipic-upload.jks'
$keystorePropsPath = Join-Path $nativeRoot 'keystore.properties'

Write-Host '=== Recipic Android Upload Keystore Setup ===' -ForegroundColor Cyan
Write-Host "Native Android root: $nativeRoot"
Write-Host "Default keystore path (outside repo): $defaultKeystorePath"
Write-Host ''

# Locate keytool from JAVA_HOME or Temurin 17
$keytoolCandidates = @(
    $(if ($env:JAVA_HOME) { Join-Path $env:JAVA_HOME 'bin\keytool.exe' }),
    'C:\Users\Administrator\.jdks\temurin-17\bin\keytool.exe',
    'C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe'
) | Where-Object { $_ -and (Test-Path $_) }

$keytoolExe = $keytoolCandidates | Select-Object -First 1
if (-not $keytoolExe) {
    $cmd = Get-Command keytool -ErrorAction SilentlyContinue
    if ($cmd) { $keytoolExe = $cmd.Source }
}
if (-not $keytoolExe) {
    throw 'Could not locate keytool.exe. Install JDK 17 or Android Studio JBR and set JAVA_HOME.'
}
Write-Host "Using keytool: $keytoolExe"

if (Test-Path $keystorePropsPath) {
    Write-Warning "keystore.properties already exists at: $keystorePropsPath"
    $confirmOverwrite = Read-Host 'Type OVERWRITE to replace keystore.properties, or press Enter to abort'
    if ($confirmOverwrite -ne 'OVERWRITE') {
        Write-Host 'Aborted without changing existing signing configuration.' -ForegroundColor Yellow
        exit 0
    }
}

$customPath = Read-Host "Keystore file path (press Enter for $defaultKeystorePath)"
$keystorePath = if ([string]::IsNullOrWhiteSpace($customPath)) { $defaultKeystorePath } else { $customPath.Trim() }

if (Test-Path $keystorePath) {
    throw "A keystore already exists at '$keystorePath'. Refusing to overwrite an existing upload key."
}

$keystoreDir = Split-Path -Parent $keystorePath
if (-not (Test-Path $keystoreDir)) {
    New-Item -ItemType Directory -Force -Path $keystoreDir | Out-Null
}

$keyAlias = Read-Host 'Key alias (press Enter for recipic-upload)'
if ([string]::IsNullOrWhiteSpace($keyAlias)) { $keyAlias = 'recipic-upload' } else { $keyAlias = $keyAlias.Trim() }

Write-Host ''
Write-Host 'Enter certificate Distinguished Name (DN) fields (required by Google Play / keytool):' -ForegroundColor Cyan
$cn = (Read-Host '  Common Name / Publisher Name (CN, e.g., Juan Dela Cruz or Recipic Studio)').Trim()
$ou = (Read-Host '  Organizational Unit (OU, e.g., Mobile Engineering)').Trim()
$o  = (Read-Host '  Organization (O, e.g., Your Studio or Personal Name)').Trim()
$l  = (Read-Host '  City / Locality (L, e.g., Manila)').Trim()
$st = (Read-Host '  State / Province (ST, e.g., Metro Manila)').Trim()
$c  = (Read-Host '  2-letter Country Code (C, e.g., PH)').Trim().ToUpperInvariant()

if ([string]::IsNullOrWhiteSpace($cn) -or $c.Length -ne 2) {
    throw 'Common Name (CN) and a 2-letter Country Code (C) are required.'
}

$dname = "CN=$cn, OU=$ou, O=$o, L=$l, ST=$st, C=$c"

Write-Host ''
Write-Host 'Enter a strong keystore password (at least 12 characters; input is masked):' -ForegroundColor Cyan
$secStore1 = Read-Host '  Keystore password' -AsSecureString
$secStore2 = Read-Host '  Confirm keystore password' -AsSecureString

$bstr1 = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secStore1)
$bstr2 = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secStore2)
try {
    $storePass = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr1)
    $storePassConfirm = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr2)
} finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr1)
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr2)
}

if ($storePass -ne $storePassConfirm) {
    throw 'Passwords do not match. Aborting.'
}
if ($storePass.Length -lt 12) {
    throw 'Password must be at least 12 characters long for a production Play Store upload key.'
}

# PKCS12 uses the same password for store and key by default
$keyPass = $storePass

& $keytoolExe -genkeypair `
    -v `
    -storetype PKCS12 `
    -keystore $keystorePath `
    -alias $keyAlias `
    -keyalg RSA `
    -keysize 2048 `
    -validity 10000 `
    -dname $dname `
    -storepass $storePass `
    -keypass $keyPass

if ($LASTEXITCODE -ne 0) {
    throw "keytool failed with exit code $LASTEXITCODE."
}

# Write git-ignored keystore.properties using forward slashes for Java Properties compatibility
$escapedStorePath = $keystorePath.Replace('\', '/')
$propsLines = @(
    "# Local upload signing credentials for Recipic (git-ignored; NEVER commit!)"
    "storeFile=$escapedStorePath"
    "storePassword=$storePass"
    "keyAlias=$keyAlias"
    "keyPassword=$keyPass"
)
Set-Content -Path $keystorePropsPath -Value $propsLines -Encoding UTF8

# Clear plaintext password variables from session memory
$storePass = $null
$storePassConfirm = $null
$keyPass = $null

Write-Host ''
Write-Host 'Upload keystore created and configured successfully!' -ForegroundColor Green
Write-Host "  Keystore file:       $keystorePath"
Write-Host "  Properties file:     $keystorePropsPath (git-ignored)"
Write-Host "  Key alias:           $keyAlias"
Write-Host ''
Write-Host 'CRITICAL BACKUP REMINDER:' -ForegroundColor Yellow
Write-Host '  1. Back up the .jks file and password in at least two secure offline/password-manager locations.'
Write-Host '  2. Never commit .jks or keystore.properties to Git.'
Write-Host '  3. Enroll in Google Play App Signing when creating your Play Console release.'
Write-Host '  4. Next, build a signed release AAB with:'
Write-Host '     .\gradlew.bat :app:bundleRelease -PRECIPIC_RELEASE_API_BASE_URL=https://YOUR_DEPLOYED_BACKEND -PRECIPIC_PRIVACY_POLICY_URL=https://YOUR_PRIVACY_URL --no-daemon --max-workers=2'
