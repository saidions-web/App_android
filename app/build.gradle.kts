plugins {
    alias(libs.plugins.android.application)
    id("com.google.gms.google-services")  // <-- Ajouté ici dans plugins block (moderne, remplace l'apply en bas)
}

android {
    namespace = "com.example.travelapp"
    compileSdk = 36  // <-- Simplifié, sans le { version = release(36) } – assume AGP 8+ avec version catalogs

    defaultConfig {
        applicationId = "com.example.travelapp"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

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
    implementation(libs.firebase.firestore)
    implementation(libs.firebase.inappmessaging)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Firebase
    implementation("com.google.firebase:firebase-auth:22.3.1")
    implementation("com.google.firebase:firebase-firestore:24.10.0")
    implementation("com.google.firebase:firebase-core:21.1.1")
    implementation("com.google.android.material:material:1.11.0")
    // Autres pour l'app (ajoute-les si pas déjà dans libs.versions.toml)
    implementation("androidx.recyclerview:recyclerview:1.3.2")  // Pour listes destinations
    implementation("com.github.bumptech.glide:glide:4.16.0")  // Pour images
}