package com.arpanz.lazynews

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    MainScreen()
                }
            }
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    var apiKey by remember { mutableStateOf(NewsStorage.getApiKey(context)) }

    if (apiKey == null) {
        SetupScreen { newKey ->
            NewsStorage.saveApiKey(context, newKey)
            apiKey = newKey
        }
    } else {
        NewsListScreen(apiKey!!)
    }
}

@Composable
fun SetupScreen(onKeySaved: (String) -> Unit) {
    var textInput by remember { mutableStateOf("") }
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("LazyNews Setup", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedTextField(
            value = textInput,
            onValueChange = { textInput = it },
            label = { Text("Enter Groq API Key") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = { if (textInput.isNotBlank()) onKeySaved(textInput) }, modifier = Modifier.fillMaxWidth()) {
            Text("Save & Start")
        }
    }
}

@Composable
fun NewsListScreen(apiKey: String) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    var briefingData by remember { mutableStateOf<BriefingResponse?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    val safeJson = Json { ignoreUnknownKeys = true; isLenient = true }

    LaunchedEffect(Unit) {
        val savedJson = NewsStorage.getBriefing(context)
        if (savedJson != null) {
            try {
                briefingData = safeJson.decodeFromString<BriefingResponse>(savedJson)
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        item {
            Spacer(modifier = Modifier.height(40.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Daily Brief", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                Button(
                    onClick = {
                        isLoading = true
                        coroutineScope.launch {
                            try {
                                val news = RssFetcher.fetchNewsForAI()
                                val request = GroqRequest(
                                    model = "openai/gpt-oss-120b",
                                    reasoningEffort = "medium",
                                    messages = listOf(
                                        Message(
                                            role = "system",
                                            content = """
                        You are an expert news editor for 'LazyNews'. 
                        Your goal is to provide a high-value daily briefing for busy professionals.
                        
                        1. CONTEXT: You will be provided with various news headlines and summaries.
                        2. SELECTION: Analyze all entries and select EXACTLY the 6 most significant stories of the day based on global impact, technological shifts, or major socio-political importance.
                        3. CONTENT: 
                           - 'headlineSummary': A punchy, journalistic headline.
                           - 'deepDive': A 2-3 sentence analysis explaining *why* this story matters and its potential implications.
                        4. FORMAT: Output ONLY raw JSON matching this schema: 
                        {"date": "2026-03-08", "top_stories": [{"headlineSummary": "...", "deepDive": "..."}]}
                        Do NOT include markdown blocks (```json) or any preamble.
                    """.trimIndent()
                                        ),
                                        Message(role = "user", content = news)
                                    )
                                )
                                val response = NetworkClient.groqApi.getBriefing("Bearer $apiKey", request)
                                val rawContent = response.choices.first().message.content.trim()

                                // ROBUST EXTRACTION: Finds the true JSON object within the response
                                val jsonStr = if (rawContent.contains("{")) {
                                    rawContent.substring(rawContent.indexOf("{"), rawContent.lastIndexOf("}") + 1)
                                } else rawContent

                                NewsStorage.saveBriefing(context, jsonStr)
                                BriefingWidget().updateAll(context)
                                briefingData = safeJson.decodeFromString<BriefingResponse>(jsonStr)
                            } catch (e: Exception) {
                                e.printStackTrace()
                            } finally {
                                isLoading = false
                            }
                        }
                    },
                    enabled = !isLoading
                ) {
                    Text(if (isLoading) "..." else "Refresh")
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        briefingData?.let { data ->
            item { Text("Top 6 Stories", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
            items(data.topStories) { story ->
                Text("• ${story.headlineSummary}", modifier = Modifier.padding(vertical = 8.dp))
            }
            item { HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp)) }
            item { Text("Detailed Analysis", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) }
            items(data.topStories) { story ->
                Card(modifier = Modifier.padding(bottom = 12.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(story.headlineSummary, fontWeight = FontWeight.Bold)
                        Text(story.deepDive, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}