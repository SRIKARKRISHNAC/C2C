package com.c2c.util

import com.c2c.model.ContentCategory
import com.c2c.model.Post

/**
 * Real-Time ML Impression & Dwell Time Analytics Tracker.
 * Collects implicit and explicit engagement signals from the UI.
 */
object MLAnalyticsTracker {

    fun onPostImpression(post: Post) {
        MLFeedRecommendationEngine.recordImpression(post)
    }

    fun onPostDwellTime(post: Post, watchTimeMs: Long, totalDurationMs: Long = 5000L) {
        MLFeedRecommendationEngine.recordDwellTime(post, watchTimeMs, totalDurationMs)
    }

    fun onExplicitInteraction(category: ContentCategory, weight: Float) {
        MLFeedRecommendationEngine.recordExplicitInteraction(category, weight)
    }
}
