package com.example.testkmp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Composable
@Preview
fun App() {
    val smokeApi = remember { SkieSmokeApi() }
    var platformSummary by remember { mutableStateOf("Loading...") }
    var heartbeat by remember { mutableStateOf("Stopped") }
    var observingHeartbeat by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        platformSummary = runCatching { smokeApi.loadPlatformSummary() }
            .getOrElse { "Error: ${it.message ?: "unknown"}" }
    }

    LaunchedEffect(observingHeartbeat) {
        if (!observingHeartbeat) {
            heartbeat = "Stopped"
            return@LaunchedEffect
        }
        smokeApi.observeHeartbeat(intervalMillis = 1000).collect {
            heartbeat = it.toString()
        }
    }

    MaterialTheme {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = "KMP Architecture Baseline", style = MaterialTheme.typography.titleLarge)
            Text(text = "Shared summary: $platformSummary")
            Text(text = "Heartbeat: $heartbeat")
            Button(onClick = { observingHeartbeat = !observingHeartbeat }) {
                Text(if (observingHeartbeat) "Stop Heartbeat" else "Start Heartbeat")
            }
            Text(text = Greeting().greet())
        }
    }
}
