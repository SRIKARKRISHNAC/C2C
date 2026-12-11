package com.c2c.repository

import com.c2c.model.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

@Serializable
data class PostDto(
    val id: String? = null,
    @SerialName("author_id")
    val authorId: String,
    val caption: String,
    @SerialName("media_urls")
    val mediaUrls: List<String>,
    @SerialName("content_type")
    val contentType: String,
    val category: String,
    val tags: List<String>,
    @SerialName("likes_count")
    val likesCount: Int = 0,
    @SerialName("comments_count")
    val commentsCount: Int = 0,
    @SerialName("saves_count")
    val savesCount: Int = 0,
    @SerialName("shares_count")
    val sharesCount: Int = 0,
    @SerialName("created_at")
    val createdAt: String? = null
) {
    fun toPost() = Post(
        id = id ?: "",
        authorId = authorId,
        contentType = ContentType.valueOf(contentType),
        mediaUrls = mediaUrls,
        caption = caption,
        category = ContentCategory.valueOf(category),
        tags = tags,
        metrics = PostMetrics(
            likes = likesCount,
            comments = commentsCount,
            saves = savesCount,
            shares = sharesCount
        )
    )

    companion object {
        fun fromPost(post: Post) = PostDto(
            id = if (post.id.isEmpty()) null else post.id,
            authorId = post.authorId,
            caption = post.caption,
            mediaUrls = post.mediaUrls,
            contentType = post.contentType.name,
            category = post.category.name,
            tags = post.tags,
            likesCount = post.metrics.likes,
            commentsCount = post.metrics.comments,
            savesCount = post.metrics.saves,
            sharesCount = post.metrics.shares
        )
    }
}

@Serializable
data class UserDto(
    val id: String,
    val username: String,
    @SerialName("display_name")
    val displayName: String? = null,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("cover_url")
    val coverUrl: String? = null,
    val bio: String? = null,
    @SerialName("reputation_score")
    val reputationScore: Long = 0,
    @SerialName("follower_count")
    val followerCount: Int = 0,
    @SerialName("following_count")
    val followingCount: Int = 0,
    @SerialName("post_count")
    val postCount: Int = 0,
    @SerialName("total_views")
    val totalViews: Long = 0,
    @SerialName("is_verified")
    val isVerified: Boolean = false,
    val country: String? = null
) {
    fun toUser() = User(
        id = id,
        username = username,
        displayName = displayName ?: username,
        email = "", 
        phoneNumber = "",
        dateOfBirth = kotlinx.datetime.LocalDate(1990, 1, 1),
        country = country ?: "",
        bio = bio ?: "",
        avatarUrl = avatarUrl,
        coverUrl = coverUrl,
        reputationScore = ReputationScore(currentScore = reputationScore),
        followerCount = followerCount,
        followingCount = followingCount,
        postCount = postCount,
        totalViews = totalViews,
        isVerified = isVerified
    )

    companion object {
        fun fromUser(user: User) = UserDto(
            id = user.id,
            username = user.username,
            displayName = user.displayName,
            avatarUrl = user.avatarUrl,
            coverUrl = user.coverUrl,
            bio = user.bio,
            reputationScore = user.reputationScore.currentScore,
            followerCount = user.followerCount,
            followingCount = user.followingCount,
            postCount = user.postCount,
            totalViews = user.totalViews,
            isVerified = user.isVerified,
            country = user.country
        )
    }
}

@Serializable
data class ChatMessageDto(
    val id: String? = null,
    @SerialName("sender_id")
    val senderId: String,
    @SerialName("receiver_id")
    val receiverId: String,
    val content: String,
    @SerialName("is_read")
    val isRead: Boolean = false,
    @SerialName("created_at")
    val createdAt: String? = null,
    @SerialName("media_url")
    val mediaUrl: String? = null,
    @SerialName("media_type")
    val mediaType: String? = null,
    @SerialName("view_mode")
    val viewMode: String? = "standard",
    @SerialName("view_count")
    val viewCount: Int? = 0,
    @SerialName("is_expired")
    val isExpired: Boolean? = false
)
