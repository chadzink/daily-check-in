package com.dailycheckin.android

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DailyCheckInApp : Application() {

    override fun onCreate() {
        super.onCreate()
        initFirebase()
    }

    private fun initFirebase() {
        if (FirebaseApp.getApps(this).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
                .setApiKey(BuildConfig.FIREBASE_API_KEY)
                .setApplicationId(BuildConfig.FIREBASE_APP_ID)
                .build()
            FirebaseApp.initializeApp(this, options)
        }

        if (BuildConfig.USE_FIREBASE_EMULATOR && BuildConfig.FIREBASE_AUTH_EMULATOR_HOST.isNotBlank()) {
            FirebaseAuth.getInstance().useEmulator(
                BuildConfig.FIREBASE_AUTH_EMULATOR_HOST,
                BuildConfig.FIREBASE_AUTH_EMULATOR_PORT
            )
        }
    }
}
