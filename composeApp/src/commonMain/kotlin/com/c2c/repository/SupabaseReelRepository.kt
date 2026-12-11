package com.c2c.repository

import com.c2c.model.Genre
import com.c2c.model.Post
import com.c2c.model.UserGenrePreference
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

class SupabaseReelRepository : ReelRepository {
    private val client = SupabaseModule.client

    private val _activeGenres = MutableStateFlow<List<Genre>>(emptyList())
    private val _userPreferences = MutableStateFlow<List<UserGenrePreference>>(emptyList())

    override val activeGenres: StateFlow<List<Genre>> = _activeGenres.asStateFlow()
    override val userPreferences: StateFlow<List<UserGenrePreference>> = _userPreferences.asStateFlow()

    override suspend fun fetchActiveGenres(): Result<List<Genre>> = withContext(Dispatchers.IO) {
        try {
            val genres = client.postgrest["genres"].select {
                filter { eq("is_active", true) }
            }.decodeList<Genre>()
            _activeGenres.value = genres
            Result.success(genres)
        } catch (e: Exception) {
            println("Fetch genres fallback: ${e.message}")
            val defaults = listOf(
                Genre("g1", "Gaming"), Genre("g2", "Technology"),
                Genre("g3", "Entertainment"), Genre("g4", "Lifestyle"),
                Genre("g5", "Education"), Genre("g6", "Sports"),
                Genre("g7", "Art"), Genre("g8", "Food")
            )
            _activeGenres.value = defaults
            Result.success(defaults)
        }
    }

    override suspend fun fetchUserGenrePreferences(): Result<List<UserGenrePreference>> = withContext(Dispatchers.IO) {
        val userId = client.auth.currentUserOrNull()?.id ?: return@withContext Result.success(emptyList())
        try {
            val prefs = client.postgrest["user_genres"].select {
                filter { eq("user_id", userId) }
            }.decodeList<UserGenrePreference>()
            _userPreferences.value = prefs
            Result.success(prefs)
        } catch (e: Exception) {
            Result.success(emptyList())
        }
    }

    override suspend fun saveUserGenrePreference(genreId: String, weight: Double): Result<Unit> = withContext(Dispatchers.IO) {
        val userId = client.auth.currentUserOrNull()?.id ?: return@withContext Result.failure(Exception("Not signed in"))
        try {
            client.postgrest["user_genres"].upsert(
                mapOf(
                    "user_id" to userId,
                    "genre_id" to genreId,
                    "preference_weight" to weight
                )
            )
            fetchUserGenrePreferences()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun assignGenresToReel(reelId: String, genreIds: List<String>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val payload = genreIds.map { id ->
                mapOf("reel_id" to reelId, "genre_id" to id)
            }
            client.postgrest["reel_genres"].insert(payload)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getRecommendedReels(
        discovery: Boolean,
        limit: Int,
        excludedIds: List<String>
    ): Result<List<Post>> = withContext(Dispatchers.IO) {
        try {
            val dtos = client.postgrest.rpc(
                "get_recommended_reels",
                buildJsonObject {
                    put("p_discovery", discovery)
                    put("p_limit", limit)
                    putJsonArray("p_excluded_ids") {
                        excludedIds.forEach { add(kotlinx.serialization.json.JsonPrimitive(it)) }
                    }
                }
            ).decodeList<PostDto>()
            val posts = dtos.map { it.toPost() }
            Result.success(posts)
        } catch (e: Exception) {
            println("RPC get_recommended_reels fallback: ${e.message}")
            Result.failure(e)
        }
    }

    override suspend fun recordReelInteraction(
        eventId: String,
        reelId: String,
        action: String,
        watchMs: Long,
        completionPercentage: Double
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            client.postgrest.rpc(
                "record_reel_interaction",
                buildJsonObject {
                    put("p_event_id", eventId)
                    put("p_reel_id", reelId)
                    put("p_action", action)
                    put("p_watch_ms", watchMs)
                    put("p_completion", completionPercentage)
                }
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
