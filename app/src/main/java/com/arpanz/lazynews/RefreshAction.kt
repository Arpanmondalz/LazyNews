package com.arpanz.lazynews

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll

class RefreshAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        try {
            val savedKey = NewsStorage.getApiKey(context) ?: return
            val liveNewsText = RssFetcher.fetchNewsForAI()

            val request = GroqRequest(
                model = "openai/gpt-oss-120b",
                reasoningEffort = "medium",
                messages = listOf(
                    Message(
                        role = "system",
                        content = """
                You are an expert news editor for 'LazyNews'. 
                Select EXACTLY the 6 most impactful stories from the provided data.
                Provide a punchy headline and a 2-3 sentence 'deepDive' context for each.
                Output ONLY raw JSON: {"date": "2026-03-08", "top_stories": [{"headlineSummary": "...", "deepDive": "..."}]}
            """.trimIndent()
                    ),
                    Message(role = "user", content = liveNewsText)
                )
            )

            val apiResponse = NetworkClient.groqApi.getBriefing("Bearer $savedKey", request)
            val rawContent = apiResponse.choices.first().message.content.trim()

            val jsonString = if (rawContent.contains("{")) {
                rawContent.substring(rawContent.indexOf("{"), rawContent.lastIndexOf("}") + 1)
            } else rawContent

            NewsStorage.saveBriefing(context, jsonString)
            BriefingWidget().updateAll(context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}