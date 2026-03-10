package com.example.testkmp.core.platform

import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.UIntVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.convert
import kotlinx.cinterop.get
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.pointed
import kotlinx.cinterop.ptr
import kotlinx.cinterop.reinterpret
import platform.CoreFoundation.CFRelease
import platform.Foundation.NSUserDefaults
import platform.SystemConfiguration.SCNetworkReachabilityCreateWithAddress
import platform.SystemConfiguration.SCNetworkReachabilityGetFlags
import platform.SystemConfiguration.kSCNetworkReachabilityFlagsConnectionRequired
import platform.SystemConfiguration.kSCNetworkReachabilityFlagsReachable
import platform.UIKit.UIDevice
import platform.posix.AF_INET
import platform.posix.sockaddr
import platform.posix.sockaddr_in
import platform.posix.time

actual fun platformServices(): PlatformServices = PlatformServices(
    clockProvider = IOSClockProvider(),
    deviceInfoProvider = IOSDeviceInfoProvider(),
    keyValueStorage = IOSUserDefaultsKeyValueStorage(),
    connectivityProvider = IOSNetworkConnectivityProvider(),
)

@OptIn(ExperimentalForeignApi::class)
private class IOSClockProvider : ClockProvider {
    override fun currentTimeMillis(): Long = time(null) * 1000L
}

private class IOSDeviceInfoProvider : DeviceInfoProvider {
    private val currentDevice = UIDevice.currentDevice
    override val osName: String = currentDevice.systemName()
    override val osVersion: String = currentDevice.systemVersion
}

private class IOSUserDefaultsKeyValueStorage : KeyValueStorage {
    private val defaults = NSUserDefaults.standardUserDefaults()

    override fun getString(key: String): String? = defaults.stringForKey(key)

    override fun putString(key: String, value: String) {
        defaults.setObject(value, key)
    }

    override fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }
}

@OptIn(ExperimentalForeignApi::class)
private class IOSNetworkConnectivityProvider : ConnectivityProvider {
    override fun isOnline(): Boolean = memScoped {
        val zeroAddress = alloc<sockaddr_in>()
        zeroAddress.sin_len = kotlinx.cinterop.sizeOf<sockaddr_in>().convert()
        zeroAddress.sin_family = AF_INET.convert()

        val reachability = SCNetworkReachabilityCreateWithAddress(
            null,
            zeroAddress.ptr.reinterpret<sockaddr>()
        ) ?: return@memScoped false

        val flags = alloc<UIntVar>()
        val didGetFlags = SCNetworkReachabilityGetFlags(reachability, flags.ptr.reinterpret())

        CFRelease(reachability)

        if (!didGetFlags) return@memScoped false

        val rawFlags = flags.ptr.reinterpret<UIntVar>()[0]
        val isReachable = (rawFlags and kSCNetworkReachabilityFlagsReachable) != 0u
        val needsConnection = (rawFlags and kSCNetworkReachabilityFlagsConnectionRequired) != 0u

        isReachable && !needsConnection
    }
}
