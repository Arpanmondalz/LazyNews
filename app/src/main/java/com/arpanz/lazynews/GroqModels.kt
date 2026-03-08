package com.arpanz.lazynews

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- What we SEND to Groq ---

@Serializable
data class GroqRequest(
    val model: String,
    val messages: List<Message>,
    @SerialName("response_format") val responseFormat: ResponseFormat = ResponseFormat("json_object"),
    @SerialName("reasoning_effort") val reasoningEffort: String? = null // <-- Add this new line!
)
@Serializable
data class Message(
    val role: String, // e.g., "system" or "user"
    val content: String
)

@Serializable
data class ResponseFormat(
    val type: String
)

// --- What we RECEIVE back from Groq ---

@Serializable
data class GroqResponse(
    val choices: List<Choice>
)

@Serializable
data class Choice(
    val message: Message
)