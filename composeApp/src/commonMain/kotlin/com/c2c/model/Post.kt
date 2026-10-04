package com.c2c.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class Post(
    val id: String,
    @SerialName("author_id")
    val authorId: String,
    @SerialName("content_type")
    val contentType: ContentType,
    @SerialName("media_urls")
    val mediaUrls: List<String>,
    val caption: String,
    val category: ContentCategory,
    val tags: List<String>,
    val metrics: PostMetrics = PostMetrics(),
    @SerialName("reputation_impact")
    val reputationImpact: ReputationImpact = ReputationImpact(),
    val status: PostStatus = PostStatus.Published,
    @SerialName("created_at")
    val createdAt: Long = System.currentTimeMillis(),
    @SerialName("updated_at")
    val updatedAt: Long = System.currentTimeMillis(),
)

@Serializable
enum class ContentType {
    ShortVideo,
    Image,
    Text,
    LongVideo,
    Story,
}

@Serializable
enum class ContentCategory {
    Education,
    Entertainment,
    Technology,
    Lifestyle,
    Gaming,
    Music,
    Art,
    Science,
    Business,
    Health,
    Travel,
    Food,
    Fashion,
    Sports,
    Other,
}

@Serializable
data class PostMetrics(
    val views: Long = 0,
    @SerialName("likes_count")
    val likes: Int = 0,
    @SerialName("saves_count")
    val saves: Int = 0,
    @SerialName("shares_count")
    val shares: Int = 0,
    @SerialName("comments_count")
    val comments: Int = 0,
    @SerialName("watch_time")
    val watchTime: Long = 0, // in milliseconds
    @SerialName("completion_rate")
    val completionRate: Float = 0f,
    @SerialName("engagement_rate")
    val engagementRate: Float = 0f,
)

@Serializable
data class ReputationImpact(
    val rpGained: Long = 0,
    val rpLost: Long = 0,
    val lastCalculated: Long = System.currentTimeMillis(),
)

@Serializable
enum class PostStatus {
    Draft,
    Published,
    UnderReview,
    Rejected,
    Archived,
}

@Serializable
data class Comment(
    val id: String,
    val postId: String,
    val authorId: String,
    val content: String,
    val parentCommentId: String? = null,
    val likes: Int = 0,
    val isMeaningful: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
data class Notification(
    val id: String,
    val userId: String,
    val type: NotificationType,
    val title: String,
    val message: String,
    val relatedId: String?, // postId, userId, etc.
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

@Serializable
enum class NotificationType {
    Like,
    Comment,
    Save,
    Share,
    Follow,
    Mention,
    ReputationChange,
    RankUp,
    Violation,
    GemReceived,
    System,
}