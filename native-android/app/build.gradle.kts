import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

val localProps = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

val keystoreProps = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}

fun resolvePublicUrl(key: String, fallback: String = ""): String {
    val value = localProps.getProperty(key)?.takeIf { it.isNotBlank() }
        ?: providers.gradleProperty(key).orNull?.takeIf { it.isNotBlank() }
        ?: fallback
    return value.trim().trimEnd('/')
}

fun resolveSigningValue(propKey: String, envKey: String): String? {
    val fromFile = keystoreProps.getProperty(propKey)?.trim()?.takeIf { it.isNotEmpty() }
    val fromEnv = System.getenv(envKey)?.trim()?.takeIf { it.isNotEmpty() }
    return fromFile ?: fromEnv
}

val debugApiBaseUrl = resolvePublicUrl(
    key = "RECIPIC_DEBUG_API_BASE_URL",
    fallback = "http://192.168.254.161:4000"
)
val releaseApiBaseUrl = resolvePublicUrl(
    key = "RECIPIC_RELEASE_API_BASE_URL",
    fallback = ""
)
val privacyPolicyUrl = resolvePublicUrl(
    key = "RECIPIC_PRIVACY_POLICY_URL",
    fallback = ""
)

if (releaseApiBaseUrl.isNotEmpty() && !releaseApiBaseUrl.startsWith("https://")) {
    throw GradleException(
        "RECIPIC_RELEASE_API_BASE_URL must use https:// (cleartext HTTP is forbidden in release builds)."
    )
}
if (privacyPolicyUrl.isNotEmpty() && !privacyPolicyUrl.startsWith("https://")) {
    throw GradleException(
        "RECIPIC_PRIVACY_POLICY_URL must use https://."
    )
}

val isDebugBackendConfigured = debugApiBaseUrl.startsWith("http://") || debugApiBaseUrl.startsWith("https://")
val isReleaseBackendConfigured = releaseApiBaseUrl.startsWith("https://")

val releaseStoreFilePath = resolveSigningValue("storeFile", "RECIPIC_KEYSTORE_FILE")
val releaseStorePassword = resolveSigningValue("storePassword", "RECIPIC_KEYSTORE_PASSWORD")
val releaseKeyAlias = resolveSigningValue("keyAlias", "RECIPIC_KEY_ALIAS")
val releaseKeyPassword = resolveSigningValue("keyPassword", "RECIPIC_KEY_PASSWORD")
val resolvedKeystoreFile = releaseStoreFilePath?.let { path ->
    val candidate = file(path)
    if (candidate.exists()) candidate else rootProject.file(path)
}?.takeIf { it.exists() && it.isFile }
val hasValidReleaseSigning = resolvedKeystoreFile != null &&
    !releaseStorePassword.isNullOrBlank() &&
    !releaseKeyAlias.isNullOrBlank() &&
    !releaseKeyPassword.isNullOrBlank()

android {
    namespace = "com.recipic.app"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.recipic.app"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasValidReleaseSigning) {
            create("release") {
                storeFile = resolvedKeystoreFile
                storePassword = releaseStorePassword
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword
                enableV1Signing = true
                enableV2Signing = true
                enableV3Signing = true
            }
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            buildConfigField("String", "API_BASE_URL", "\"$debugApiBaseUrl\"")
            buildConfigField("boolean", "IS_BACKEND_CONFIGURED", isDebugBackendConfigured.toString())
            buildConfigField("String", "PRIVACY_POLICY_URL", "\"$privacyPolicyUrl\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            buildConfigField("String", "API_BASE_URL", "\"$releaseApiBaseUrl\"")
            buildConfigField("boolean", "IS_BACKEND_CONFIGURED", isReleaseBackendConfigured.toString())
            buildConfigField("String", "PRIVACY_POLICY_URL", "\"$privacyPolicyUrl\"")
            if (hasValidReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.androidx.activity.compose)

    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.material3)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    implementation(libs.retrofit.core)
    implementation(libs.retrofit.serialization)
    implementation(libs.okhttp.core)
    implementation(libs.okhttp.logging)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    implementation(libs.coil.compose)
    implementation(libs.coil.network.okhttp)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
