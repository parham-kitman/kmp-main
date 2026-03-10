package com.example.testkmp.core.db

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlCursor
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlPreparedStatement
import app.cash.sqldelight.db.SqlSchema
import app.cash.sqldelight.db.TransactionCallbacks

actual fun createSharedCacheDriver(): SqlDriver = UnsupportedWasmSqlDriver

private object UnsupportedWasmSqlDriver : SqlDriver {
    override fun close() = Unit

    override fun currentTransaction(): QueryResult.TransacterTransaction? = null

    override fun newTransaction(): QueryResult.TransacterTransaction {
        throw UnsupportedOperationException("SQLDelight cache is not supported on web yet")
    }

    override fun notifyListeners(vararg queryKeys: String) = Unit

    override fun removeListener(listener: QueryResult.Listener, queryKeys: Array<out String>) = Unit

    override fun addListener(listener: QueryResult.Listener, queryKeys: Array<out String>) = Unit

    override fun execute(
        identifier: Int?,
        sql: String,
        parameters: Int,
        binders: (SqlPreparedStatement.() -> Unit)?,
    ): QueryResult<Long> {
        throw UnsupportedOperationException("SQLDelight cache is not supported on web yet")
    }

    override fun <R> executeQuery(
        identifier: Int?,
        sql: String,
        mapper: (SqlCursor) -> QueryResult<R>,
        parameters: Int,
        binders: (SqlPreparedStatement.() -> Unit)?,
    ): QueryResult<R> {
        throw UnsupportedOperationException("SQLDelight cache is not supported on web yet")
    }

    override fun <R> transaction(
        noEnclosing: Boolean,
        body: QueryResult.TransacterTransaction.() -> R,
    ): R {
        throw UnsupportedOperationException("SQLDelight cache is not supported on web yet")
    }

    override fun <R> transactionWithReturn(
        noEnclosing: Boolean,
        body: QueryResult.TransacterTransaction.() -> R,
    ): R {
        throw UnsupportedOperationException("SQLDelight cache is not supported on web yet")
    }

    override fun schema(): SqlSchema<QueryResult.Value<Unit>> {
        throw UnsupportedOperationException("SQLDelight cache is not supported on web yet")
    }

    override fun afterVersion(
        afterVersion: Long,
        block: TransactionCallbacks.() -> Unit,
    ) {
        throw UnsupportedOperationException("SQLDelight cache is not supported on web yet")
    }
}
