plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")
}

val adminPassword = providers.gradleProperty("salonAdminPassword")
    .orElse(providers.environmentVariable("SALON_ADMIN_PASSWORD"))
    .orElse("")
    .get()
val escapedAdminPassword = adminPassword
    .replace("\\", "\\\\")
    .replace("\"", "\\\"")
    .replace("\n", "\\n")
    .replace("\r", "\\r")

android {
    buildFeatures {
        buildConfig = true
    }
    namespace = "com.example.beatysalon"
    compileSdk {
        version = release(36)
    }

    defaultConfig {
        applicationId = "com.example.beatysalon"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        buildConfigField("String", "ADMIN_PASSWORD", "\"$escapedAdminPassword\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation("androidx.lifecycle:lifecycle-viewmodel:2.8.7")
    implementation("androidx.lifecycle:lifecycle-livedata:2.8.7")

    // Firebase Firestore
    implementation(platform("com.google.firebase:firebase-bom:35.1.0"))
    implementation("com.google.firebase:firebase-firestore")

    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}