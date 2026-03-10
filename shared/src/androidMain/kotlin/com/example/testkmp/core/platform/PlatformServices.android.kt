package com.example.testkmp.core.platform

import android.content.Context
import android.os.Build
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

actual fun platformServices(): PlatformServices = PlatformServices(
    clockProvider = AndroidClockProvider(),
    deviceInfoProvider = AndroidDeviceInfoProvider(),
    keyValueStorage = AndroidSharedPreferencesKeyValueStorage(),
    connectivityProvider = AndroidConnectivityProvider(),
)

private class AndroidClockProvider : ClockProvider {
    override fun currentTimeMillis(): Long = System.currentTimeMillis()
}

private class AndroidDeviceInfoProvider : DeviceInfoProvider {
    override val osName: String = "Android"
    override val osVersion: String = Build.VERSION.RELEASE ?: Build.VERSION.SDK_INT.toString()
}

private class AndroidSharedPreferencesKeyValueStorage : KeyValueStorage {
    private val context: Context = AndroidPlatformRuntime.requireAppContext()
    private val sharedPreferences = context.getSharedPreferences("shared_kv", Context.MODE_PRIVATE)

    override fun getString(key: String): String? = sharedPreferences.getString(key, null)

    override fun putString(key: String, value: String) {
        sharedPreferences.edit().putString(key, value).apply()
    }

    override fun remove(key: String) {
        sharedPreferences.edit().remove(key).apply()
    }
}

private class AndroidConnectivityProvider : ConnectivityProvider {
    private val context: Context = AndroidPlatformRuntime.requireAppContext()
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    override fun isOnline(): Boolean {
        val activeNetwork = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
