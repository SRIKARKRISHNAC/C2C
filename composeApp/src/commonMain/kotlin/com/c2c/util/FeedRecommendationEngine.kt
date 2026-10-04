package com.c2c.util

import com.c2c.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.exp
import kotlin.math.max

/**
 * Advanced Recommendation Algorithm Engine for C2C Feeds & Reels.
 * Handles Zero-Follower cold start discovery, dynamic category affinity learning,
 * viral scoring, recency decay, and interleaved sponsored/ad content injection.
 */
object FeedRecommendationEngine {

    // Dynamic User Interest Profile
    private val _categoryAffinities = MutableStateFlow<Map<ContentCategory, Float>>(
        ContentCategory.entries.associateWith { 1.0f }
    )
    val categoryAffinities: StateFlow<Map<ContentCategory, Float>> = _categoryAffinities.asStateFlow()

    /**
     * Record a positive interaction (like, save, comment, watch) with a category
     * to dynamically adapt the user's feed in real time.
     */
    fun recordCategoryInteraction(category: ContentCategory, weight: Float = 0.25f) {
        val current = _categoryAffinities.value.toMutableMap()
        val oldWeight = current[category] ?: 1.0f
        current[category] = (oldWeight + weight).coerceAtMost(3.5f)
        _categoryAffinities.value = current
    }

    /**
     * Calculates algorithmic recommendation score for a given post/reel.
     */
    fun calculateScore(post: Post, now: Long = System.currentTimeMillis()): Double {
        val likesScore = post.metrics.likes * 2.0
        val savesScore = post.metrics.saves * 3.5
        val sharesScore = post.metrics.shares * 4.0
        val commentsScore = post.metrics.comments * 2.5
        val viewsScore = post.metrics.views / 100.0

        val baseVirality = likesScore + savesScore + sharesScore + commentsScore + viewsScore + 10.0

        // User Interest Affinity Multiplier
        val categoryAffinity = _categoryAffinities.value[post.category] ?: 1.0f

        // Recency Decay Multiplier (decay over hours)
        val ageInHours = max(0.0, (now - post.createdAt) / (1000.0 * 60.0 * 60.0))
        val recencyMultiplier = exp(-0.02 * ageInHours).coerceAtLeast(0.2)

        return baseVirality * categoryAffinity * recencyMultiplier
    }

    /**
     * Ranks and sorts a list of real posts according to algorithmic recommendation score.
     */
    fun rankPosts(posts: List<Post>): List<Post> {
        if (posts.isEmpty()) return emptyList()
        val now = System.currentTimeMillis()
        val ranked = posts.sortedByDescending { calculateScore(it, now) }
        return injectSponsoredContent(ranked)
    }

    /**
     * Interleaves sponsored ad cards into a feed list.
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

    /**
     * Generates Promoted Ads & Sponsored Creator Spotlight Cards.
     */
    private fun generateSponsoredAds(): List<Post> {
        return listOf(
            Post(
                id = "ad_1",
                authorId = "TechGems Pro • Sponsored",
                contentType = ContentType.Image,
                mediaUrls = listOf("https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?auto=format&fit=crop&w=1080&q=80"),
                caption = "🚀 Upgrade your creator studio! Get 50% extra Gems on your first top-up today. Tap to Claim!",
                category = ContentCategory.Technology,
                tags = listOf("sponsored", "ad", "promoted"),
                metrics = PostMetrics(views = 250000, likes = 18500, saves = 4200, shares = 1200, comments = 310)
            )
        )
    }
}
