package com.c2c.repository

import com.c2c.model.*
import com.c2c.util.BloomEngine
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class SupabaseBloomRepository : BloomRepository {
    private val client = SupabaseModule.client
    private val _userGarden = MutableStateFlow(BloomGarden(userId = "current_user"))
    override val userGarden: StateFlow<BloomGarden> = _userGarden.asStateFlow()

    override suspend fun plantBloom(
        creatorId: String,
        creatorUsername: String,
        creatorRank: CreatorRank,
        seedType: SeedType
    ): Result<BloomGarden> = withContext(Dispatchers.IO) {
        val current = _userGarden.value
        val updated = BloomEngine.plantBloom(current, creatorId, creatorUsername, creatorRank, seedType)
        _userGarden.value = updated

        val userId = client.auth.currentUserOrNull()?.id ?: "current_user"
        try {
            client.postgrest["blooms"].insert(
                mapOf(
                    "user_id" to userId,
                    "creator_id" to creatorId,
                    "creator_username" to creatorUsername,
                    "growth_stage" to GrowthStage.Seed.name
                )
            )
        } catch (e: Exception) {
            println("Bloom insert fallback: ${e.message}")
        }

        Result.success(updated)
    }

    override suspend fun recordInteraction(creatorId: String): Result<BloomGarden> = withContext(Dispatchers.IO) {
        val current = _userGarden.value
        val updated = BloomEngine.recordInteraction(current, creatorId)
        _userGarden.value = updated
        Result.success(updated)
    }

    override fun getFriendGarden(friendId: String): Result<BloomGarden> {
        return Result.success(BloomGarden(userId = friendId))
    }
}
