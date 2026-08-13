package com.c2c.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String,
    val username: String,
    val displayName: String,
    val email: String,
    val phoneNumber: String,
    val dateOfBirth: LocalDate,
    val country: String,
    val bio: String = "",
    val avatarUrl: String? = null,
    val coverUrl: String? = null,
    val reputationScore: ReputationScore = ReputationScore(),
    val followerCount: Int = 0,
    val followingCount: Int = 0,
    val postCount: Int = 0,
    val totalViews: Long = 0,
    val totalSaves: Int = 0,
    val isVerified: Boolean = false,
    val isIdentityVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class ReputationScore(
    val currentScore: Long = 0,
    val rank: CreatorRank = CreatorRank.Bronze,
    val totalPositiveRP: Long = 0,
    val totalNegativeRP: Long = 0,
    val rankProgress: Float = 0f,
    val violationHistory: List<Violation> = emptyList(),
    val rpHistory: List<RPEvent> = emptyList(),
) {
    val nextRank: CreatorRank?
        get() = CreatorRank.values().firstOrNull { it.minScore > currentScore }
    
    val progressToNextRank: Float
        get() = nextRank?.let { (currentScore - rank.minScore).toFloat() / (it.minScore - rank.minScore) } ?: 1f
}

@Serializable
enum class CreatorRank(val minScore: Long, val maxScore: Long, val label: String) {
    Bronze(0, 5_000, "Bronze"),
    Silver(5_001, 20_000, "Silver"),
    Gold(20_001, 75_000, "Gold"),
    Platinum(75_001, 200_000, "Platinum"),
    Diamond(200_001, 500_000, "Diamond"),
    Elite(500_001, 1_000_000, "Elite"),
    Legendary(1_000_001, 5_000_000, "Legendary"),
    Icon(5_000_001, Long.MAX_VALUE, "Icon");
}

@Serializable
data class Violation(
    val id: String,
    val type: ViolationType,
    val penalty: Int,
    val description: String,
    val timestamp: Long,
    val isAppealed: Boolean = false,
    val appealStatus: AppealStatus = AppealStatus.None,
)

@Serializable
enum class ViolationType {
    ConfirmedReport,
    SpamActivity,
    FakeEngagement,
    Harassment,
    CopyrightStrike,
    HateSpeech,
    RepeatedViolations,
}

@Serializable
enum class AppealStatus {
    None,
    Pending,
    Approved,
    Rejected,
}

@Serializable
data class RPEvent(
    val id: String,
    val action: RPAction,
    val points: Int,
    val sourcePostId: String?,
    val sourceUserId: String?,
    val timestamp: Long,
)

@Serializable
enum class RPAction(val points: Int) {
    View(10),
    Like(15),
    Save(25),
    Share(20),
    MeaningfulComment(18),
    Follow(30),
    ProfileVisit(2),
    ConfirmedReport(-100),
    SpamActivity(-250),
    FakeEngagement(-300),
    Harassment(-400),
    CopyrightStrike(-500),
    HateSpeech(-500)
}