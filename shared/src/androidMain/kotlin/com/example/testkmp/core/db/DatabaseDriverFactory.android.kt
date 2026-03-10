package com.example.testkmp.core.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.example.testkmp.core.platform.AndroidPlatformRuntime
import com.example.testkmp.db.cache.SharedCacheDatabase

actual fun createSharedCacheDriver(): SqlDriver {
    val context = AndroidPlatformRuntime.requireAppContext()
    return AndroidSqliteDriver(
        schema = SharedCacheDatabase.Schema,
        context = context,
        name = "shared_cache.db",
    )
}
