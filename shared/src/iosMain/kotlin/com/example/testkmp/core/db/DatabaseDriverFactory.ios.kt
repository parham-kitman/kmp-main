package com.example.testkmp.core.db

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.example.testkmp.db.cache.SharedCacheDatabase

actual fun createSharedCacheDriver(): SqlDriver {
    return NativeSqliteDriver(
        schema = SharedCacheDatabase.Schema,
        name = "shared_cache.db",
    )
}
