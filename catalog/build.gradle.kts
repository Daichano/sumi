plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val runNumber: Int = System.getenv("GITHUB_RUN_NUMBER")?.toIntOrNull() ?: 1
val gitSha: String = (System.getenv("GITHUB_SHA") ?: "local").take(7)

android {
    namespace = "com.daichano.sumi.catalog"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.daichano.sumi.catalog"
        minSdk = 31
        targetSdk = 35
        versionCode = runNumber
        versionName = "0.1.$runNumber"
        buildConfigField("String", "GIT_SHA", "\"$gitSha\"")
    }

    // 見本アプリは権限もデータも持たないので、鍵とパスワードはリポジトリに置く(他のアプリはこうしない)。
    signingConfigs {
        create("release") {
            storeFile = rootProject.file("keystore/catalog.p12")
            storeType = "pkcs12"
            storePassword = "sumi-catalog"
            keyAlias = "catalog"
            keyPassword = "sumi-catalog"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("release")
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
}

dependencies {
    implementation(project(":ds"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.core:core-ktx:1.15.0")
}
