
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
}

android {

    namespace = "com.example.mytugasakhir"

    // Menggunakan Android API 37
    compileSdk {
        version = release(37)
    }

    defaultConfig {

        applicationId = "com.example.mytugasakhir"

        // Android 8.0 ke atas, sesuai SRS
        minSdk = 26

        targetSdk = 36

        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner =
            "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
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
}

dependencies {

    implementation(platform(libs.androidx.compose.bom))

    // ========================================
    // ANDROID CORE DAN LIFECYCLE
    // ========================================

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.activity.compose)

    // ========================================
    // JETPACK COMPOSE
    // ========================================

    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)

    // ========================================
    // NAVIGATION COMPOSE
    // ========================================

    implementation(libs.androidx.navigation.compose)

    // ========================================
    // VIEWMODEL - MVVM
    // ========================================

    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)

    // ========================================
    // RETROFIT REST API
    // ========================================

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)

    // ========================================
    // OKHTTP
    // ========================================

    implementation(libs.okhttp)

    // ========================================
    // KOTLIN COROUTINES
    // ========================================

    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.kotlinx.coroutines.android)

    // ========================================
    // UNIT TEST
    // ========================================

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)

    // ========================================
    // ANDROID INSTRUMENTATION TEST
    // ========================================

    androidTestImplementation(
        platform(libs.androidx.compose.bom)
    )

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    androidTestImplementation(
        libs.androidx.compose.ui.test.junit4
    )

    // ========================================
    // DEBUG TOOLS
    // ========================================

    debugImplementation(libs.androidx.compose.ui.tooling)

    debugImplementation(
        libs.androidx.compose.ui.test.manifest
    )
}
