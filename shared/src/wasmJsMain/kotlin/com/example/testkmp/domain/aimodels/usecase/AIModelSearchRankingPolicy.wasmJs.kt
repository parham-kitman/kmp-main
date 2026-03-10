package com.example.testkmp.domain.aimodels.usecase

import kotlinx.datetime.Clock

internal actual fun platformCurrentTimeMillis(): Long = Clock.System.now().toEpochMilliseconds()
