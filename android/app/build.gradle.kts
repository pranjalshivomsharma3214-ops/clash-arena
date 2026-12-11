plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.clasharena.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.clasharena.player"
        minSdk = 23
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"
    }

    flavorDimensions += "portal"
    productFlavors {
        create("player") {
            dimension = "portal"
            applicationId = "com.clasharena.player"
            resValue("string", "app_name", "CLASH ARENA Player")
            buildConfigField("String", "START_URL", "\"https://pranjalshivomsharma3214-ops.github.io/clash-arena/player/\"")
        }
        create("admin") {
            dimension = "portal"
            applicationId = "com.clasharena.admin"
            resValue("string", "app_name", "CLASH ARENA Admin")
            buildConfigField("String", "START_URL", "\"https://pranjalshivomsharma3214-ops.github.io/clash-arena/admin/\"")
        }
    }

    buildFeatures { buildConfig = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation("androidx.activity:activity-ktx:1.9.3")
}
