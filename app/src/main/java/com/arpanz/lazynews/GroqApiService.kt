package com.arpanz.lazynews

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface GroqApiService {

    // This connects to the base URL we will set up later
    @POST("v1/chat/completions")
    suspend fun getBriefing(
        @Header("Authorization") apiKey: String,
        @Body request: GroqRequest
    ): GroqResponse

}