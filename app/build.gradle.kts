plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
}

android {
    namespace = "com.example.eventossya"

    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.eventossya"
        minSdk = 26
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

    buildFeatures {
        compose = true
    }
}

dependencies {

    // ===== ANDROID CORE =====
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)

    // ===== COMPOSE =====
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation("androidx.compose.material:material-icons-extended")

    // Google Fonts para Compose (Inter)
    implementation("androidx.compose.ui:ui-text-google-fonts:1.7.8")

    // ===== FIREBASE =====
    implementation(platform("com.google.firebase:firebase-bom:34.9.0"))

    // Analytics
    implementation("com.google.firebase:firebase-analytics")

    // Authentication
    implementation("com.google.firebase:firebase-auth")
    
    // Firestore
    implementation("com.google.firebase:firebase-firestore")

    // Cloud Functions
    implementation("com.google.firebase:firebase-functions")

    // ===== GOOGLE LOGIN / CREDENTIAL MANAGER =====

    // Credential Manager API
    implementation("androidx.credentials:credentials:1.5.0")

    // Credential Manager con Google Play Services
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0")

    // Google Identity (ID Token)
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    // ===== VIEWMODEL PARA COMPOSE =====
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")

    // ===== DATASTORE (Persistencia de tema) =====
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // ===== NAVIGATION =====
    implementation("androidx.navigation:navigation-compose:2.8.8")

    // ===== CAMERAX + ML KIT (NUEVO) =====
    implementation("androidx.camera:camera-camera2:1.4.2")
    implementation("androidx.camera:camera-lifecycle:1.4.2")
    implementation("androidx.camera:camera-view:1.4.2")
    implementation("com.google.mlkit:barcode-scanning:17.3.0")

    // ===== COROUTINES PLAY SERVICES =====
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.8.1")

    // ===== TEST =====
    testImplementation(libs.junit)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
}
