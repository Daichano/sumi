// sumi の共通部品。各アプリは git submodule で取り込み、settings.gradle.kts で
//   include(":sumi"); project(":sumi").projectDir = file("sumi/ds")
// とする。プラグインの版はアプリ側のルート build.gradle.kts で決める。
plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.daichano.sumi"
    compileSdk = 35

    defaultConfig {
        minSdk = 31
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
    api(composeBom)
    api("androidx.compose.ui:ui")
    api("androidx.compose.material3:material3")
    api("androidx.compose.foundation:foundation")
    implementation("androidx.compose.ui:ui-text-google-fonts")
}
