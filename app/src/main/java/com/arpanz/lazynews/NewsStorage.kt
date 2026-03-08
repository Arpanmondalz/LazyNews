package com.arpanz.lazynews

import android.content.Context

object NewsStorage {

    // Inside NewsStorage object in NewsStorage.kt
    private const val KEY_API = "groq_api_key"

    fun saveApiKey(context: Context, key: String) {
        val prefs = context.getSharedPreferences("LazyNewsPrefs", Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_API, key).apply()
    }

    fun getApiKey(context: Context): String? {
        val prefs = context.getSharedPreferences("LazyNewsPrefs", Context.MODE_PRIVATE)
        return prefs.getString(KEY_API, null)
    }
    private const val PREFS_NAME = "LazyNewsPrefs"
    private const val KEY_BRIEFING = "latest_briefing_json"

    // The app uses this to jot down the AI's response
    fun saveBriefing(context: Context, jsonString: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_BRIEFING, jsonString).apply()
    }

    // The widget uses this to read the latest response
    fun getBriefing(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_BRIEFING, null)
    }
}