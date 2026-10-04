package com.c2c.model

import kotlinx.datetime.LocalDate
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class User(
    val id: String,
    val username: String,
    @SerialName("display_name")
    val displayName: String,
    val email: String,
    @SerialName("phone_number")
    val phoneNumber: String,
    @SerialName("date_of_birth")
    val dateOfBirth: LocalDate,
    val country: String,
    val bio: String = "",
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("cover_url")
    val coverUrl: String? = null,
    @SerialName("reputation_score")
    val reputationScore: ReputationScore = ReputationScore(),
    @SerialName("follower_count")
    val followerCount: Int = 0,
    @SerialName("following_count")
    val followingCount: Int = 0,
    @SerialName("post_count")
    val postCount: Int = 0,
    @SerialName("total_views")
    val totalViews: Long = 0,
    @SerialName("total_saves")
    val totalSaves: Int = 0,
    @SerialName("is_verified")
    val isVerified: Boolean = false,
    @SerialName("is_identity_verified")
    val isIdentityVerified: Boolean = false,
    @SerialName("created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @SerialName("updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
data class ReputationScore(
    @SerialName("reputation_score")
    val currentScore: Long = 0,
    val rank: CreatorRank = CreatorRank.Bronze,
    @SerialName("total_positive_rp")
    val totalPositiveRP: Long = 0,
    @SerialName("total_negative_rp")
    val totalNegativeRP: Long = 0,
    @SerialName("rank_progress")
    val rankProgress: Float = 0f,
    @SerialName("violation_history")
    val violationHistory: List<Violation> = emptyList(),
    @SerialName("rp_history")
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