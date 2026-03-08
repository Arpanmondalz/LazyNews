package com.arpanz.lazynews

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object NetworkClient {
    // Groq's API URL
    private const val GROQ_BASE_URL = "https://api.groq.com/openai/"

    private val jsonConfig = Json {
        ignoreUnknownKeys = true // CRITICAL: This ignores the "reasoning" field from Groq
        coerceInputValues = true
        isLenient = true
    }

    // 1. Configure JSON to be forgiving. If Groq sends an extra field we didn't ask for, the app won't crash.
    private val json = Json { ignoreUnknownKeys = true }

    // 2. Set up a logger. This is CRUCIAL for debugging. It prints the exact network traffic to your Logcat.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // 3. Build the OkHttpClient. We give it a long 60-second timeout because LLMs can take a few seconds to think.
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    // 4. Build the actual Retrofit instance and connect it to our GroqApiService blueprint
    val groqApi: GroqApiService by lazy {
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
            .baseUrl(GROQ_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(GroqApiService::class.java)
    }
}