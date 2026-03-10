package com.example.testkmp.core.platform

import android.content.Context

object AndroidPlatformRuntime {
    @Volatile
    private var appContext: Context? = null

    fun initialize(context: Context) {
        appContext = context.applicationContext
    }

    fun requireAppContext(): Context {
        return checkNotNull(appContext) {
            "AndroidPlatformRuntime is not initialized. Call AndroidPlatformRuntime.initialize(context) in app startup."
        }
    }
}
