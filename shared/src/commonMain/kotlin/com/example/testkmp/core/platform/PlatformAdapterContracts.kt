package com.example.testkmp.core.platform

interface ClockProvider {
    fun currentTimeMillis(): Long
}

interface DeviceInfoProvider {
    val osName: String
    val osVersion: String
}

interface KeyValueStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
}

interface ConnectivityProvider {
    fun isOnline(): Boolean
}
