package com.c2c.model

import kotlinx.serialization.Serializable

@Serializable
data class BloomGarden(
    val userId: String,
    val blooms: List<Bloom> = emptyList(),
    val currentBiome: BiomeType = BiomeType.Mixed,
    val season: Season = Season.current(),
    val yearbookEntries: List<YearbookEntry> = emptyList(),
    val lastUpdated: Long = System.currentTimeMillis(),
)

@Serializable
data class Bloom(
    val id: String,
    val creatorId: String,
    val creatorUsername: String,
    val creatorRank: CreatorRank,
    val seedType: SeedType,
    val growthStage: GrowthStage = GrowthStage.Seed,
    val plantedAt: Long = System.currentTimeMillis(),
    val validatedAt: Long = 0,
    val lastInteractionAt: Long = System.currentTimeMillis(),
    val petalCount: Int = 0,
    val isFossil: Boolean = false,
    val biome: BiomeType = BiomeType.Mixed,
) {
    val ageInDays: Int
        get() = ((System.currentTimeMillis() - plantedAt) / (1000 * 60 * 60 * 24)).toInt()
    
    val isValidated: Boolean
        get() = validatedAt > 0
    
    val isWilted: Boolean
        get() = growthStage == GrowthStage.Wilting || growthStage == GrowthStage.Fossil
}

@Serializable
enum class SeedType {
    Save,           // Deep engagement - save
    FullRewatch,    // Watched content fully multiple times
    InTimelineReaction, // Meaningful reaction in timeline
}

@Serializable
enum class GrowthStage {
    Seed,           // Just planted, 0-7 days validating
    Sprouting,      // Validated, starting to grow
    Growing,        // Actively growing with creator's RS
    Blooming,       // Full bloom at tier thresholds
    Cascading,      // Multiple blooms from viral spike
    Steady,         // RS flat, holding steady
    Wilting,        // Gentle decline after 60+ days stagnation
    Fossil,         // Permanent - ban or severe downgrade
}

@Serializable
enum class BiomeType {
    Kitchen,        // Food creators
    Studio,         // Art/Design creators
    Lab,            // Science/Education creators
    Stage,          // Entertainment/Music creators
    Workshop,       // Technology/Business creators
    Arena,          // Gaming/Sports creators
    Sanctuary,      // Health/Lifestyle creators
    Atelier,        // Fashion creators
    Observatory,    // Travel creators
    Mixed,          // Mixed categories
}

@Serializable
data class Season(
    val id: Int,
    val name: String,
    val startDate: Long,
    val endDate: Long,
    val ambience: String, // Visual theme identifier
) {
    companion object {
        fun current(): Season {
            // 8-week seasons starting from launch
            val launchDate = 1723334400000L // Aug 11, 2024
            val weeksSinceLaunch = (System.currentTimeMillis() - launchDate) / (1000L * 60 * 60 * 24 * 7)
            val seasonIndex = (weeksSinceLaunch / 8).toInt()
            return Season(
                id = seasonIndex,
                name = "Season ${seasonIndex + 1}",
                startDate = launchDate + (seasonIndex * 8L * 7 * 24 * 60 * 60 * 1000),
                endDate = launchDate + ((seasonIndex + 1) * 8L * 7 * 24 * 60 * 60 * 1000),
                ambience = "season_${(seasonIndex % 4) + 1}"
            )
        }
    }
}

@Serializable
data class YearbookEntry(
    val year: Int,
    val gardenSnapshot: String, // Serialized garden state
    val totalBlooms: Int,
    val topBiome: BiomeType,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class FriendGardenVisit(
    val visitorId: String,
    val hostId: String,
    val visitedAt: Long = System.currentTimeMillis(),
    val screenshotTaken: Boolean = false,
)