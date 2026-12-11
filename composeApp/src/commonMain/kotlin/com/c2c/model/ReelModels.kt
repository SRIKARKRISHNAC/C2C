package com.c2c.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Genre(
    val id: String,
    val name: String,
    @SerialName("parent_id") val parentId: String? = null,
    @SerialName("is_active") val isActive: Boolean = true
)

@Serializable
data class UserGenrePreference(
    @SerialName("user_id") val userId: String,
    @SerialName("genre_id") val genreId: String,
    @SerialName("preference_weight") val preferenceWeight: Double = 1.0
)

@Serializable
data class ReelInteraction(
    val id: String = "",
    @SerialName("event_id") val eventId: String,
    @SerialName("user_id") val userId: String = "",
    @SerialName("reel_id") val reelId: String,
    val action: String, // 'view', 'like', 'comment', 'share', 'save', 'skip', 'replay', 'not_interested'
    @SerialName("watch_duration_ms") val watchDurationMs: Long = 0,
    @SerialName("completion_percentage") val completionPercentage: Double = 0.0
)

@Serializable
data class ReelImpression(
    val id: String = "",
    @SerialName("user_id") val userId: String = "",
    @SerialName("reel_id") val reelId: String,
    @SerialName("feed_session_id") val feedSessionId: String? = null,
    val position: Int = 0,
    val source: String = "personalized" // 'personalized', 'discovery', 'following'
)

data class RecommendationParams(
    val discovery: Boolean = false,
    val limit: Int = 10,
    val excludedIds: List<String> = emptyList()
)
