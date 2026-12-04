import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties().apply {
    if (keystorePropertiesFile.exists()) {
        keystorePropertiesFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.xpf.ch340_host"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.xpf.ch340_host"
        minSdk = 21
        // The bundled CH34x driver creates PendingIntents and registers broadcast
        // receivers without the flags required for targetSdk 31+. Keep targetSdk 30
        // until the vendor driver is updated. See docs/MIGRATION.md.
        targetSdk = 30
        versionCode = 2
        versionName = "2.0.0"
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            create("release") {
                storeFile = rootProject.file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("release")
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        viewBinding = true
    }

    androidResources {
        // Ship only the four supported UI languages (English is the default),
        // and generate locale_config.xml so Android 13+ can show them in the
        // system per-app language settings.
        localeFilters += setOf("en", "zh-rCN", "ja", "ko")
        generateLocaleConfig = true
    }

    lint {
        // The closed-source WCH driver cannot run with targetSdk 31+. This sample
        // is distributed via GitHub, not Google Play, so the Play target-API
        // requirement does not apply. See docs/MIGRATION.md.
        disable += "ExpiredTargetSdkVersion"
    }
}

dependencies {
    implementation(project(":ch340-library"))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    testImplementation(libs.junit)
}
