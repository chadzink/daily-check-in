plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.dailycheckin.android"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.dailycheckin.android"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    buildTypes {
        debug {
            val apiBaseUrl = (project.findProperty("DAILYCHECKIN_DEBUG_API_URL") as String?)
                ?: "http://10.0.2.2:8080/api/"
            val authEmulatorHost = (project.findProperty("FIREBASE_AUTH_EMULATOR_HOST_ANDROID") as String?)
                ?: "10.0.2.2"
            val authEmulatorPort = (project.findProperty("FIREBASE_AUTH_EMULATOR_PORT_ANDROID") as String?)
                ?: "9099"
            buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", "true")
            buildConfigField("String", "FIREBASE_AUTH_EMULATOR_HOST", "\"$authEmulatorHost\"")
            buildConfigField("int", "FIREBASE_AUTH_EMULATOR_PORT", authEmulatorPort)
            buildConfigField("String", "FIREBASE_PROJECT_ID", "\"dailycheckin-local\"")
            buildConfigField("String", "FIREBASE_API_KEY", "\"fake-local-api-key\"")
            buildConfigField("String", "FIREBASE_APP_ID", "\"1:000000000000:android:dailycheckinlocal\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val apiBaseUrl = (project.findProperty("DAILYCHECKIN_PROD_API_URL") as String?)
                ?: "https://dailycheckin.example.com/api/"
            val fbProjectId = (project.findProperty("FIREBASE_PROJECT_ID") as String?) ?: "dailycheckin-prod"
            val fbApiKey = (project.findProperty("FIREBASE_API_KEY") as String?) ?: ""
            val fbAppId = (project.findProperty("FIREBASE_APP_ID") as String?) ?: ""
            buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", "false")
            buildConfigField("String", "FIREBASE_AUTH_EMULATOR_HOST", "\"\"")
            buildConfigField("int", "FIREBASE_AUTH_EMULATOR_PORT", "0")
            buildConfigField("String", "FIREBASE_PROJECT_ID", "\"$fbProjectId\"")
            buildConfigField("String", "FIREBASE_API_KEY", "\"$fbApiKey\"")
            buildConfigField("String", "FIREBASE_APP_ID", "\"$fbAppId\"")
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

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    implementation(libs.androidx.hilt.navigation.compose)

    implementation(libs.retrofit)
    implementation(libs.retrofit.kotlinx.serialization)
    implementation(libs.okhttp)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.play.services)

    implementation(libs.androidx.datastore.preferences)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.auth)

    testImplementation(libs.junit)
    testImplementation(libs.mockk)
    testImplementation(libs.turbine)
    testImplementation(libs.kotlinx.coroutines.test)

    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)

    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
