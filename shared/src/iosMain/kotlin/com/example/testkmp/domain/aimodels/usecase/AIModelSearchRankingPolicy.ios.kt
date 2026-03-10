package com.example.testkmp.domain.aimodels.usecase

import kotlinx.cinterop.ExperimentalForeignApi
import platform.posix.time

@OptIn(ExperimentalForeignApi::class)
internal actual fun platformCurrentTimeMillis(): Long =
    time(null) * 1000L
