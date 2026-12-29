import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Secrets live in local.properties (never committed) or, on CI, in environment variables.
val localProperties = Properties().apply {
    val f = rootProject.file("local.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
val openPriceEngineApiKey: String =
    localProperties.getProperty("openPriceEngine.apiKey") ?: System.getenv("OPEN_PRICE_ENGINE_API_KEY") ?: ""

android {
    namespace = "uk.org.ndovu.valuedash"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "uk.org.ndovu.valuedash"
        minSdk = 26
        targetSdk = 37
        versionCode = 25
        versionName = "1.4.3"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        buildConfigField("String", "OPEN_PRICE_ENGINE_API_KEY", "\"$openPriceEngineApiKey\"")
    }

    buildTypes {
        release {
            optimization {
                enable = true
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    lint {
        // Reports for GitHub code scanning; the CI decides what fails the build
        sarifReport = true
        abortOnError = false
    }
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }

}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.11.0")
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)

    // Retrofit & Gson
    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // Room Database
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)


    // Jetpack DataStore Preferences
    implementation(libs.androidx.datastore.preferences)

    // Coil Image Loading
    implementation(libs.coil.compose)

    // CameraX & ML Kit: barcodes, plus on-device text recognition for shelf-price and nutrition labels (Google Play services model, no AI service)
    implementation("com.google.android.gms:play-services-mlkit-text-recognition:19.0.2")
    implementation(libs.camerax.core)
    implementation(libs.camerax.camera2)
    implementation(libs.camerax.lifecycle)
    implementation(libs.camerax.view)
    implementation(libs.mlkit.barcode.scanning)

    // Google Play Services Location
    implementation(libs.play.services.location)


    // Unit Testing
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}
