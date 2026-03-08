package com.arpanz.lazynews

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BriefingResponse(
    val date: String,
    @SerialName("top_stories") val topStories: List<NewsStory>
)

@Serializable
data class NewsStory(
    val id: Int? = null,
    val category: String? = null,
    @SerialName("headlineSummary") val headlineSummary: String,
    @SerialName("deepDive") val deepDive: String
)