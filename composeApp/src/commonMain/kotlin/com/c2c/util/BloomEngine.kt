package com.c2c.util

import com.c2c.model.BiomeType
import com.c2c.model.Bloom
import com.c2c.model.BloomGarden
import com.c2c.model.CreatorRank
import com.c2c.model.GrowthStage
import com.c2c.model.SeedType
import com.c2c.model.Season
import com.c2c.model.YearbookEntry

object BloomEngine {
    
    private const val VALIDATION_PERIOD_DAYS = 7
    private const val WILT_THRESHOLD_DAYS = 60
    private const val WILT_DURATION_DAYS = 21 // 2-3 weeks
    
    fun plantBloom(
        garden: BloomGarden,
        creatorId: String,
        creatorUsername: String,
        creatorRank: CreatorRank,
        seedType: SeedType
    ): BloomGarden {
        // Check if bloom already exists for this creator
        val existingIndex = garden.blooms.indexOfFirst { it.creatorId == creatorId }
        
        val newBloom = Bloom(
            id = generateId(),
            creatorId = creatorId,
            creatorUsername = creatorUsername,
            creatorRank = creatorRank,
            seedType = seedType,
            biome = determineBiome(creatorRank) // Simplified - would use creator's category
        )
        
        val updatedBlooms = if (existingIndex >= 0) {
            garden.blooms.toMutableList().apply { this[existingIndex] = newBloom }
        } else {
            garden.blooms + newBloom
        }
        
        return garden.copy(
            blooms = updatedBlooms,
            currentBiome = determineDominantBiome(updatedBlooms),
            lastUpdated = System.currentTimeMillis()
        )
    }
    
    fun updateGarden(garden: BloomGarden, creatorRanks: Map<String, CreatorRank>): BloomGarden {
        val updatedBlooms = garden.blooms.map { bloom ->
            val currentRank = creatorRanks[bloom.creatorId] ?: bloom.creatorRank
            updateBloom(bloom, currentRank)
        }
        
        val newSeason = Season.current()
        val hasSeasonChanged = newSeason.id != garden.season.id
        
        var updatedGarden = garden.copy(
            blooms = updatedBlooms,
            currentBiome = determineDominantBiome(updatedBlooms),
            season = if (hasSeasonChanged) newSeason else garden.season,
            lastUpdated = System.currentTimeMillis()
        )
        
        // Create yearbook entry on anniversary
        if (hasSeasonChanged && newSeason.id % 6 == 0) { // Every 6 seasons = ~1 year
            updatedGarden = createYearbookEntry(updatedGarden)
        }
        
        return updatedGarden
    }
    
    private fun updateBloom(bloom: Bloom, currentRank: CreatorRank): Bloom {
        if (bloom.isFossil) return bloom
        
        val daysSincePlanted = bloom.ageInDays
        val daysSinceInteraction = (System.currentTimeMillis() - bloom.lastInteractionAt) / (1000 * 60 * 60 * 24)
        
        // Validation period (first 7 days)
        if (!bloom.isValidated) {
            if (daysSincePlanted >= VALIDATION_PERIOD_DAYS) {
                return bloom.copy(
                    growthStage = GrowthStage.Sprouting,
                    validatedAt = System.currentTimeMillis(),
                    petalCount = rankToPetalCount(currentRank)
                )
            }
            return bloom.copy(growthStage = GrowthStage.Seed)
        }
        
        // Check for wilting (60+ days no interaction)
        if (daysSinceInteraction >= WILT_THRESHOLD_DAYS && bloom.growthStage != GrowthStage.Fossil) {
            val wiltProgress = minOf(1f, (daysSinceInteraction - WILT_THRESHOLD_DAYS).toFloat() / WILT_DURATION_DAYS)
            
            return if (wiltProgress >= 1f) {
                // Permanent fossil
                bloom.copy(
                    growthStage = GrowthStage.Fossil,
                    isFossil = true
                )
            } else {
                bloom.copy(growthStage = GrowthStage.Wilting)
            }
        }
        
        // Normal growth based on rank
        val targetPetals = rankToPetalCount(currentRank)
        val newStage = when {
            currentRank != bloom.creatorRank && currentRank.ordinal > bloom.creatorRank.ordinal -> {
                // Rank up - cascading blooms
                GrowthStage.Cascading
            }
            targetPetals > bloom.petalCount -> GrowthStage.Growing
            targetPetals == bloom.petalCount && bloom.petalCount > 0 -> GrowthStage.Blooming
            else -> GrowthStage.Steady
        }
        
        return bloom.copy(
            creatorRank = currentRank,
            growthStage = newStage,
            petalCount = targetPetals,
            lastInteractionAt = System.currentTimeMillis()
        )
    }
    
    fun recordInteraction(garden: BloomGarden, creatorId: String): BloomGarden {
        val updatedBlooms = garden.blooms.map { bloom ->
            if (bloom.creatorId == creatorId) {
                bloom.copy(lastInteractionAt = System.currentTimeMillis())
            } else bloom
        }
        return garden.copy(blooms = updatedBlooms, lastUpdated = System.currentTimeMillis())
    }
    
    private fun rankToPetalCount(rank: CreatorRank): Int {
        return when (rank) {
            CreatorRank.Bronze -> 1
            CreatorRank.Silver -> 2
            CreatorRank.Gold -> 3
            CreatorRank.Platinum -> 5
            CreatorRank.Diamond -> 8
            CreatorRank.Elite -> 13
            CreatorRank.Legendary -> 21
            CreatorRank.Icon -> 34
        }
    }
    
    private fun determineBiome(rank: CreatorRank): BiomeType {
        // In real app, this would be based on creator's content category
        return BiomeType.values()[rank.ordinal % BiomeType.values().size]
    }
    
    private fun determineDominantBiome(blooms: List<Bloom>): BiomeType {
        return blooms
            .groupBy { it.biome }
            .maxByOrNull { it.value.size }?.key
            ?: BiomeType.Mixed
    }
    
    private fun createYearbookEntry(garden: BloomGarden): BloomGarden {
        val entry = YearbookEntry(
            year = garden.season.id / 6,
            gardenSnapshot = garden.blooms.joinToString(";") { "${it.creatorId}:${it.growthStage}" },
            totalBlooms = garden.blooms.size,
            topBiome = garden.currentBiome
        )
        return garden.copy(yearbookEntries = garden.yearbookEntries + entry)
    }
    
    private fun generateId(): String = java.util.UUID.randomUUID().toString()
}