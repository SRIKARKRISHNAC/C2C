package com.c2c.repository

import com.c2c.model.Genre
import com.c2c.model.Post
import com.c2c.model.UserGenrePreference
import kotlinx.coroutines.flow.StateFlow

interface ReelRepository {
    val activeGenres: StateFlow<List<Genre>>
    val userPreferences: StateFlow<List<UserGenrePreference>>

    suspend fun fetchActiveGenres(): Result<List<Genre>>
    suspend fun fetchUserGenrePreferences(): Result<List<UserGenrePreference>>
    suspend fun saveUserGenrePreference(genreId: String, weight: Double): Result<Unit>
    suspend fun assignGenresToReel(reelId: String, genreIds: List<String>): Result<Unit>

    suspend fun getRecommendedReels(
        discovery: Boolean = false,
        limit: Int = 10,
        excludedIds: List<String> = emptyList()
    ): Result<List<Post>>

    suspend fun recordReelInteraction(
        eventId: String,
        reelId: String,
        action: String,
        watchMs: Long = 0,
        completionPercentage: Double = 0.0
    ): Result<Unit>
}
