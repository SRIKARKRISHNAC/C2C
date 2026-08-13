package com.c2c.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Post(
    val id: String,
    val authorId: String,
    val contentType: ContentType,
    val mediaUrls: List<String>,
    val caption: String,
    val category: ContentCategory,
    val tags: List<String>,
    val metrics: PostMetrics = PostMetrics(),
    val reputationImpact: ReputationImpact = ReputationImpact(),
    val status: PostStatus = PostStatus.Published,
    val createdAt: Long = System.currentTimeMillis(),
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
    val likes: Int = 0,
    val saves: Int = 0,
    val shares: Int = 0,
    val comments: Int = 0,
    val watchTime: Long = 0, // in milliseconds
    val completionRate: Float = 0f,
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