package com.arpanz.lazynews

import android.annotation.SuppressLint
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Column
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import kotlinx.serialization.json.Json
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.clickable
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.layout.Row
import androidx.glance.layout.Alignment
import androidx.glance.action.actionStartActivity
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items

// Deep, matte blue theme
val DarkMatteBlue = Color(0xFF0F172A)
val RelaxedGray = Color(0xFF94A3B8)

class BriefingWidget : GlanceAppWidget() {

    @SuppressLint("RestrictedApi")
    override suspend fun provideGlance(context: Context, id: GlanceId) {

        // 1. Read the saved JSON string
        val savedJson = NewsStorage.getBriefing(context)

        var displayDate = "Daily Brief"
        var stories = listOf<String>()

        if (savedJson != null) {
            try {
                // Use the same robust parser as MainActivity
                val jsonParser = Json { ignoreUnknownKeys = true; isLenient = true }
                val briefingData = jsonParser.decodeFromString<BriefingResponse>(savedJson)

                displayDate = briefingData.date
                // Extract headlines and ensure we take up to 6
                stories = briefingData.topStories.map { it.headlineSummary }
            } catch (e: Exception) {
                stories = listOf("Error parsing news data.")
            }
        }

        provideContent {
            Column(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .background(DarkMatteBlue)
                    .padding(16.dp)
                    .cornerRadius(24.dp)
                    .clickable(onClick = actionStartActivity<MainActivity>())
            ) {
                // Header Row
                Row(
                    modifier = GlanceModifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Vertical.CenterVertically
                ) {
                    Column(modifier = GlanceModifier.defaultWeight()) {
                        Text(
                            text = "Top 6 Stories",
                            style = TextStyle(color = ColorProvider(Color.White), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        )
                        Text(
                            text = displayDate,
                            style = TextStyle(color = ColorProvider(RelaxedGray), fontSize = 12.sp)
                        )
                    }

                    Image(
                        provider = ImageProvider(android.R.drawable.stat_notify_sync),
                        contentDescription = "Refresh",
                        modifier = GlanceModifier
                            .padding(8.dp)
                            .clickable(onClick = actionRunCallback<RefreshAction>())
                    )
                }

                Spacer(modifier = GlanceModifier.height(12.dp))

                // 2. The Fix: Use LazyColumn so all 6 stories are scrollable
                if (stories.isEmpty()) {
                    Text(
                        text = "Tap refresh to fetch news",
                        style = TextStyle(color = ColorProvider(RelaxedGray))
                    )
                } else {
                    LazyColumn(modifier = GlanceModifier.fillMaxSize()) {
                        items(stories) { storyText ->
                            Column {
                                Text(
                                    text = "• $storyText",
                                    style = TextStyle(
                                        color = ColorProvider(Color.White),
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.sp
                                    ),
                                    modifier = GlanceModifier.fillMaxWidth().padding(vertical = 6.dp)
                                )
                                Spacer(modifier = GlanceModifier.height(8.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

class BriefingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BriefingWidget()
}