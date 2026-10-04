package com.c2c.util

import com.c2c.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sqrt

/**
 * Production Machine Learning Recommendation & Personalization Engine for C2C.
 * Implements Vector Space Cosine Similarity, Multi-Objective Optimization (MOO),
 * Dwell-Time Watch Ratio Feedback Loops, Anti-Fatigue Capping, and Velocity-Based Trending.
 */
object MLFeedRecommendationEngine {

    // Multi-Dimensional User Interest Vector
    private val categoryAffinities = MutableStateFlow<Map<ContentCategory, Float>>(
        ContentCategory.entries.associateWith { 1.0f }
    )
    val userCategoryAffinities: StateFlow<Map<ContentCategory, Float>> = categoryAffinities.asStateFlow()

    private val tagAffinities = mutableMapOf<String, Float>()
    private val recentAuthorIds = mutableListOf<String>()
    private val recentCategoryHistory = mutableListOf<ContentCategory>()

    /**
     * Computes Cosine Similarity between User Interest Vector and Content Item Vector.
     */
    fun calculateCosineSimilarity(post: Post): Double {
        val userVector = categoryAffinities.value
        val itemCategory = post.category
        val userVal = userVector[itemCategory]?.toDouble() ?: 1.0

        // Item vector weight for its category
        val itemVal = 1.0

        // Calculate magnitude
        val userMagnitude = sqrt(userVector.values.sumOf { (it * it).toDouble() })
        val itemMagnitude = 1.0

        if (userMagnitude == 0.0) return 0.5
        val dotProduct = userVal * itemVal
        val sim = dotProduct / (userMagnitude * itemMagnitude)

        // Factor in Tag Affinities
        var tagBonus = 0.0
        post.tags.forEach { tag ->
            val cleanTag = tag.lowercase().removePrefix("#")
            tagBonus += (tagAffinities[cleanTag] ?: 0.0f) * 0.1
        }

        return (sim + tagBonus).coerceIn(0.1, 1.0)
    }

    /**
     * Dwell-Time Watch Ratio Feedback Loop.
     * Continuously refines the ML model based on how long the user watched/viewed a post.
     */
    fun recordDwellTime(post: Post, watchTimeMs: Long, totalDurationMs: Long = 5000L) {
        val completionRatio = (watchTimeMs.toDouble() / max(1000.0, totalDurationMs.toDouble())).coerceIn(0.0, 2.0)

        val deltaWeight = when {
            completionRatio >= 0.85 -> 0.4f  // High engagement / watched to end
            completionRatio >= 0.50 -> 0.2f  // Moderate view
            completionRatio <= 0.15 -> -0.15f // Quick skip / low interest
            else -> 0.05f
        }

        updateCategoryWeight(post.category, deltaWeight)

        // Update Tag Weights
        post.tags.forEach { tag ->
            val cleanTag = tag.lowercase().removePrefix("#")
            val current = tagAffinities[cleanTag] ?: 0.0f
            tagAffinities[cleanTag] = (current + deltaWeight * 0.5f).coerceIn(-1.0f, 3.0f)
        }
    }

    /**
     * Record explicit engagement (like, save, comment, share)
     */
    fun recordExplicitInteraction(category: ContentCategory, actionWeight: Float) {
        updateCategoryWeight(category, actionWeight)
    }

    private fun updateCategoryWeight(category: ContentCategory, delta: Float) {
        val currentMap = categoryAffinities.value.toMutableMap()
        val old = currentMap[category] ?: 1.0f
        currentMap[category] = (old + delta).coerceIn(0.2f, 4.0f)
        categoryAffinities.value = currentMap
    }

    /**
     * Multi-Objective Optimization (MOO) Recommendation Score
     */
    fun calculateMLScore(post: Post, now: Long = System.currentTimeMillis()): Double {
        // 1. Vector Similarity Score
        val similarityScore = calculateCosineSimilarity(post)

        // 2. Engagement Velocity Score
        val likesScore = post.metrics.likes * 2.0
        val savesScore = post.metrics.saves * 3.5
        val sharesScore = post.metrics.shares * 4.5
        val commentsScore = post.metrics.comments * 2.5
        val viewsScore = post.metrics.views / 150.0
        val viralityVelocity = likesScore + savesScore + sharesScore + commentsScore + viewsScore

        // 3. Recency Exponential Decay
        val ageInHours = max(0.0, (now - post.createdAt) / (1000.0 * 60.0 * 60.0))
        val recencyWeight = exp(-0.015 * ageInHours).coerceAtLeast(0.15)

        // 4. Anti-Fatigue Penalty (Frequency Capping)
        var fatiguePenalty = 0.0
        val authorSeenCount = recentAuthorIds.count { it == post.authorId }
        val categorySeenCount = recentCategoryHistory.count { it == post.category }
        if (authorSeenCount > 0) fatiguePenalty += authorSeenCount * 25.0
        if (categorySeenCount > 3) fatiguePenalty += (categorySeenCount - 3) * 10.0

        // Composite Multi-Objective Weighted Score
        val composite = (similarityScore * 100.0) + (viralityVelocity * recencyWeight) - fatiguePenalty
        return max(1.0, composite)
    }

    /**
     * Track recently viewed item to update Anti-Fatigue Capping history.
     */
    fun recordImpression(post: Post) {
        recentAuthorIds.add(post.authorId)
        if (recentAuthorIds.size > 20) recentAuthorIds.removeAt(0)

        recentCategoryHistory.add(post.category)
        if (recentCategoryHistory.size > 20) recentCategoryHistory.removeAt(0)
    }

    /**
     * Ranks posts using the Multi-Objective ML Score.
     */
    fun rankPostsML(posts: List<Post>): List<Post> {
        val now = System.currentTimeMillis()
        return posts.sortedByDescending { calculateMLScore(it, now) }
    }

    /**
     * Generates Trending Velocity Feed (calculates highest virality rate per hour).
     */
    fun generateTrendingVelocityFeed(posts: List<Post>): List<Post> {
        val now = System.currentTimeMillis()
        return posts.sortedByDescending { post ->
            val ageHours = max(0.5, (now - post.createdAt) / (1000.0 * 3600.0))
            val totalEngagement = post.metrics.likes * 3.0 + post.metrics.saves * 4.0 + post.metrics.comments * 3.0 + post.metrics.shares * 5.0
            totalEngagement / ageHours
        }
    }

    /**
     * Interleaves Sponsored Ad Cards every 4-5 items.
     */
    fun injectSponsoredContent(posts: List<Post>): List<Post> {
        if (posts.isEmpty()) return posts
        val result = mutableListOf<Post>()
        val sponsoredPool = generateSponsoredAds()

        posts.forEachIndexed { index, post ->
            result.add(post)
            if ((index + 1) % 4 == 0) {
                val adIndex = ((index + 1) / 4 - 1) % sponsoredPool.size
                result.add(sponsoredPool[adIndex])
            }
        }
        return result
    }

    private fun generateSponsoredAds(): List<Post> {
        return listOf(
            Post(
                id = "ad_1",
                authorId = "TechGems Pro • Sponsored",
                contentType = ContentType.Image,
                mediaUrls = listOf("https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=1080&q=80"),
                caption = "🚀 Level up your C2C Studio! Get 50% extra Gems on your first top-up today. Tap to Claim!",
                category = ContentCategory.Technology,
                tags = listOf("sponsored", "ad", "promoted"),
                metrics = PostMetrics(views = 250000, likes = 18500, saves = 4200, shares = 1200, comments = 310)
            ),
            Post(
                id = "ad_2",
                authorId = "C2C Studio • Sponsored",
                contentType = ContentType.ShortVideo,
                mediaUrls = listOf("https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?auto=format&fit=crop&w=1080&q=1920"),
                caption = "🌟 Featured Creator Academy! Boost your Reputation Score & unlock Silver Rank status.",
                category = ContentCategory.Education,
                tags = listOf("sponsored", "ad", "creator"),
                metrics = PostMetrics(views = 180000, likes = 14200, saves = 3100, shares = 950, comments = 180)
            )
        )
    }
}
