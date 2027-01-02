import java.io.File
import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

// Release signing: the key file is kept outside the repo. local.properties points at its
// properties file (yopa.signing.properties=...). Without it, the release build is unsigned.
val signingProps = Properties()
rootProject.file("local.properties").takeIf { it.exists() }?.let { localFile ->
    val local = Properties().apply { localFile.inputStream().use { load(it) } }
    local.getProperty("yopa.signing.properties")?.let { path ->
        val keyFile = File(path)
        if (keyFile.exists()) keyFile.inputStream().use { signingProps.load(it) }
    }
}

android {
    namespace = "com.jorgonzalez.yopa"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.jorgonzalez.yopa"
        minSdk = 26
        targetSdk = 35
        versionCode = 14
        versionName = "0.11.0"
    }

    signingConfigs {
        create("release") {
            if (signingProps.isNotEmpty()) {
                storeFile = file(signingProps.getProperty("storeFile"))
                storePassword = signingProps.getProperty("storePassword")
                keyAlias = signingProps.getProperty("keyAlias")
                keyPassword = signingProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (signingProps.isNotEmpty()) {
                signingConfig = signingConfigs.getByName("release")
            }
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
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.exifinterface:exifinterface:1.4.2")
    debugImplementation("androidx.compose.ui:ui-tooling")

    testImplementation("junit:junit:4.13.2")
}
