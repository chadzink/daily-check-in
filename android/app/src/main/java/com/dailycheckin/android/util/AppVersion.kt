package com.dailycheckin.android.util

import com.dailycheckin.android.BuildConfig

fun formatAppVersionLabel(): String {
    val base = "v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) · ${BuildConfig.GIT_SHA}"
    return if (BuildConfig.BUILD_TYPE == "release") {
        base
    } else {
        "$base · ${BuildConfig.BUILD_TYPE}"
    }
}
