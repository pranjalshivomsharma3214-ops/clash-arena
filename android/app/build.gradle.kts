plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.clasharena.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.clasharena.player"
        minSdk = 23
        targetSdk = 35
        versionCode = 2
        versionName = "2.0.0"
    }

    flavorDimensions += "portal"
    productFlavors {
        create("player") {
            dimension = "portal"
            applicationId = "com.clasharena.player"
            resValue("string", "app_name", "CLASH ARENA Player")
            buildConfigField("String", "APP_ROLE", "\"PLAYER\"")
        }
        create("admin") {
            dimension = "portal"
            applicationId = "com.clasharena.admin"
            resValue("string", "app_name", "CLASH ARENA Admin")
            buildConfigField("String", "APP_ROLE", "\"ADMIN\"")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
}

dependencies {
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.9.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui:1.7.6")
    implementation("androidx.compose.ui:ui-tooling-preview:1.7.6")
    implementation("androidx.compose.material3:material3:1.3.1")
    implementation("androidx.compose.material:material-icons-extended:1.7.6")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
}
