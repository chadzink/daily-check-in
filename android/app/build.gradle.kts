import java.util.Properties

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

    val gitSha: String = runCatching {
        val process = ProcessBuilder("git", "rev-parse", "--short", "HEAD")
            .directory(rootProject.projectDir)
            .redirectErrorStream(true)
            .start()
        val output = process.inputStream.bufferedReader().readText().trim()
        if (process.waitFor() == 0 && output.isNotBlank()) output else "unknown"
    }.getOrDefault("unknown")

    defaultConfig {
        applicationId = "com.dailycheckin.android"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        buildConfigField("String", "GIT_SHA", "\"$gitSha\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }
    }

    val localProps = Properties().apply {
        val localFile = rootProject.file("local.properties")
        if (localFile.exists()) {
            localFile.inputStream().use { load(it) }
        }
    }

    fun resolveProp(name: String, default: String): String {
        val fromProject = (project.findProperty(name) as String?)?.takeIf { it.isNotBlank() }
        if (fromProject != null) return fromProject
        val fromLocal = localProps.getProperty(name)?.takeIf { it.isNotBlank() }
        return fromLocal ?: default
    }

    buildTypes {
        debug {
            val apiBaseUrl = resolveProp("DAILYCHECKIN_DEBUG_API_URL", "http://10.0.2.2:8080/api/")
            val authEmulatorHost = resolveProp("FIREBASE_AUTH_EMULATOR_HOST_ANDROID", "10.0.2.2")
            val authEmulatorPort = resolveProp("FIREBASE_AUTH_EMULATOR_PORT_ANDROID", "9099")
            buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", "true")
            buildConfigField("boolean", "SHOW_DEMO_BUTTON", "true")
            buildConfigField("boolean", "ENABLE_HTTP_LOGGING", "true")
            buildConfigField("String", "DEMO_EMAIL", "\"demo@dailycheckin.com\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"Password123!\"")
            buildConfigField("String", "FIREBASE_AUTH_EMULATOR_HOST", "\"$authEmulatorHost\"")
            buildConfigField("int", "FIREBASE_AUTH_EMULATOR_PORT", authEmulatorPort)
            buildConfigField("String", "FIREBASE_PROJECT_ID", "\"dailycheckin-local\"")
            buildConfigField("String", "FIREBASE_API_KEY", "\"fake-local-api-key\"")
            buildConfigField("String", "FIREBASE_APP_ID", "\"1:000000000000:android:dailycheckinlocal\"")
        }
        create("prodDebug") {
            initWith(getByName("debug"))
            matchingFallbacks += listOf("debug")
            val apiBaseUrl = resolveProp("DAILYCHECKIN_PROD_API_URL", "https://checkin.chadzink.com/api/")
            val fbProjectId = resolveProp("FIREBASE_PROJECT_ID", "dailycheckin-prod")
            val fbApiKey = resolveProp("FIREBASE_API_KEY", "")
            val fbAppId = resolveProp("FIREBASE_APP_ID", "")
            buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", "false")
            buildConfigField("boolean", "SHOW_DEMO_BUTTON", "false")
            buildConfigField("boolean", "ENABLE_HTTP_LOGGING", "false")
            buildConfigField("String", "DEMO_EMAIL", "\"\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
            buildConfigField("String", "FIREBASE_AUTH_EMULATOR_HOST", "\"\"")
            buildConfigField("int", "FIREBASE_AUTH_EMULATOR_PORT", "0")
            buildConfigField("String", "FIREBASE_PROJECT_ID", "\"$fbProjectId\"")
            buildConfigField("String", "FIREBASE_API_KEY", "\"$fbApiKey\"")
            buildConfigField("String", "FIREBASE_APP_ID", "\"$fbAppId\"")
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            val apiBaseUrl = resolveProp("DAILYCHECKIN_PROD_API_URL", "https://checkin.chadzink.com/api/")
            val fbProjectId = resolveProp("FIREBASE_PROJECT_ID", "dailycheckin-prod")
            val fbApiKey = resolveProp("FIREBASE_API_KEY", "")
            val fbAppId = resolveProp("FIREBASE_APP_ID", "")
            buildConfigField("String", "API_BASE_URL", "\"$apiBaseUrl\"")
            buildConfigField("boolean", "USE_FIREBASE_EMULATOR", "false")
            buildConfigField("boolean", "SHOW_DEMO_BUTTON", "false")
            buildConfigField("boolean", "ENABLE_HTTP_LOGGING", "false")
            buildConfigField("String", "DEMO_EMAIL", "\"\"")
            buildConfigField("String", "DEMO_PASSWORD", "\"\"")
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
