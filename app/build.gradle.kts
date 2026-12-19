plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

fun stripPlatformTagPrefix(raw: String): String =
    raw.trim()
        .replace(Regex("^(android|apk|ios|ipa|windows|win|exe)-", RegexOption.IGNORE_CASE), "")
        .replace(Regex("^v", RegexOption.IGNORE_CASE), "")
        .trim()

val resolvedVersionName: String = run {
    val prop = providers.gradleProperty("appVersionName").orNull?.let(::stripPlatformTagPrefix)
    if (!prop.isNullOrBlank()) {
        prop
    } else {
        val gitTag = runCatching {
            providers.exec {
                commandLine("git", "describe", "--tags", "--abbrev=0")
            }.standardOutput.asText.get().let(::stripPlatformTagPrefix)
        }.getOrNull()
        if (!gitTag.isNullOrBlank()) gitTag else "1.0.0"
    }
}

val resolvedVersionCode: Int = run {
    val propCode = providers.gradleProperty("appVersionCode").orNull?.toIntOrNull()
    if (propCode != null && propCode > 0) {
        propCode
    } else {
        val parts = resolvedVersionName.split(".", "-", "+").mapNotNull { it.toIntOrNull() }
        if (parts.isNotEmpty()) {
            val major = parts.getOrElse(0) { 1 }.coerceIn(0, 99)
            val minor = parts.getOrElse(1) { 0 }.coerceIn(0, 99)
            val patch = parts.getOrElse(2) { 0 }.coerceIn(0, 99)
            (major * 10000 + minor * 100 + patch).coerceAtLeast(1)
        } else {
            1
        }
    }
}

android {
    namespace = "com.flipclock.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.flipclock.app"
        minSdk = 24
        targetSdk = 35
        versionCode = resolvedVersionCode
        versionName = resolvedVersionName

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    val rootDebugKeystore = file("${rootDir}/debug.keystore")
    if (rootDebugKeystore.exists()) {
        signingConfigs {
            create("debugConfig") {
                storeFile = rootDebugKeystore
                storePassword = "android"
                keyAlias = "androiddebugkey"
                keyPassword = "android"
            }
        }
    }

    buildTypes {
        debug {
            if (rootDebugKeystore.exists()) {
                signingConfig = signingConfigs.getByName("debugConfig")
            }
        }
        release {
            isMinifyEnabled = false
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
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.00")
    implementation(composeBom)

    implementation("androidx.core:core-ktx:1.13.1")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.6")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    debugImplementation("androidx.compose.ui:ui-tooling")
}
