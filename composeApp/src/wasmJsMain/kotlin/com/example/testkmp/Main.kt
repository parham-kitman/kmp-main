package com.example.testkmp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import kotlinx.browser.document
import org.w3c.dom.HTMLElement

private data class WebAiModel(
    val name: String,
    val provider: String,
    val category: String,
)

private val webAiModels = listOf(
    WebAiModel(name = "Apple Foundation", provider = "Apple", category = "On-device"),
    WebAiModel(name = "Gemini 2.5 Flash", provider = "Google", category = "Cloud"),
    WebAiModel(name = "GPT-5 mini", provider = "OpenAI", category = "Cloud"),
    WebAiModel(name = "Claude Sonnet", provider = "Anthropic", category = "Cloud"),
)

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val root = document.getElementById("root") as? HTMLElement ?: return
    ComposeViewport(root) {
        WebAiModelsApp()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WebAiModelsApp() {
    MaterialTheme {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("AI Models") }
                )
            }
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(
                    top = innerPadding.calculateTopPadding() + 16.dp,
                    bottom = 16.dp,
                    start = 16.dp,
                    end = 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item {
                    Text(
                        text = "Basic Web prototype (Wasm) — AI Models page only",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }

                items(webAiModels) { model ->
                    AiModelCard(model)
                }
            }
        }
    }
}

@Composable
private fun AiModelCard(model: WebAiModel) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(text = model.name, style = MaterialTheme.typography.titleMedium)
            Text(text = "Provider: ${model.provider}", style = MaterialTheme.typography.bodyMedium)
            Text(text = "Category: ${model.category}", style = MaterialTheme.typography.bodySmall)
        }
    }
}
