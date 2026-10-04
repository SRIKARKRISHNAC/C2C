package com.c2c.repository

import com.c2c.model.Comment
import com.c2c.model.ContentCategory
import com.c2c.model.Post
import com.c2c.util.MLAnalyticsTracker
import com.c2c.util.MLFeedRecommendationEngine
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SupabasePostRepository : PostRepository {
    private val client = SupabaseModule.client

    private val _homeFeed = MutableStateFlow<List<Post>>(emptyList())
    private val _userPosts = MutableStateFlow<List<Post>>(emptyList())
    private val _reelsFeed = MutableStateFlow<List<Post>>(emptyList())
    private val _followingFeed = MutableStateFlow<List<Post>>(emptyList())
    private val _trendingFeed = MutableStateFlow<List<Post>>(emptyList())

    override val homeFeed: StateFlow<List<Post>> = _homeFeed.asStateFlow()
    override val userPosts: StateFlow<List<Post>> = _userPosts.asStateFlow()
    override val reelsFeed: StateFlow<List<Post>> = _reelsFeed.asStateFlow()
    override val followingFeed: StateFlow<List<Post>> = _followingFeed.asStateFlow()
    override val trendingFeed: StateFlow<List<Post>> = _trendingFeed.asStateFlow()

    init {
        // Fetch real posts from Supabase database on initialization
        CoroutineScope(Dispatchers.IO).launch {
            fetchHomeFeed()
        }
    }

    suspend fun fetchHomeFeed() = withContext(Dispatchers.IO) {
        try {
            val dtos = client.postgrest["posts"].select {
                order("created_at", order = Order.DESCENDING)
                limit(50)
            }.decodeList<PostDto>()

            val realPosts = dtos.map { it.toPost() }
            if (realPosts.isNotEmpty()) {
                val ranked = MLFeedRecommendationEngine.rankPostsML(realPosts)
                _homeFeed.value = ranked
                _trendingFeed.value = MLFeedRecommendationEngine.generateTrendingVelocityFeed(ranked)
                _reelsFeed.value = ranked.filter { it.contentType == com.c2c.model.ContentType.ShortVideo }
                _followingFeed.value = ranked
            }
        } catch (e: Exception) {
            println("Fetch posts from Supabase database fallback: ${e.message}")
        }
    }

    override suspend fun createPost(post: Post): Result<Post> = withContext(Dispatchers.IO) {
        val newPost = if (post.id.isEmpty()) post.copy(id = "post_${System.currentTimeMillis()}") else post
        val createdPost = try {
            val dto = PostDto.fromPost(newPost)
            val createdDto = client.postgrest["posts"].insert(dto).decodeSingle<PostDto>()
            createdDto.toPost()
        } catch (e: Exception) {
            println("Supabase post creation fallback: ${e.message}")
            newPost
        }

        _homeFeed.value = listOf(createdPost) + _homeFeed.value
        _userPosts.value = listOf(createdPost) + _userPosts.value
        _followingFeed.value = listOf(createdPost) + _followingFeed.value
        if (createdPost.contentType == com.c2c.model.ContentType.ShortVideo) {
            _reelsFeed.value = listOf(createdPost) + _reelsFeed.value
        }

        Result.success(createdPost)
    }

    override suspend fun likePost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        updatePostMetricsLocally(postId) { it.copy(likes = it.likes + 1) }

        try {
            client.postgrest.rpc("increment_likes", buildJsonObject {
                put("post_id", postId)
            })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.success(Unit)
        }
    }

    override suspend fun unlikePost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        updatePostMetricsLocally(postId) { it.copy(likes = maxOf(0, it.likes - 1)) }
        try {
            client.postgrest.rpc("decrement_likes", buildJsonObject {
                put("post_id", postId)
            })
            Result.success(Unit)
        } catch (e: Exception) {
            Result.success(Unit)
        }
    }

    override suspend fun savePost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        updatePostMetricsLocally(postId) { it.copy(saves = it.saves + 1) }
        Result.success(Unit)
    }

    override suspend fun unsavePost(postId: String): Result<Unit> = Result.success(Unit)

    override suspend fun sharePost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        updatePostMetricsLocally(postId) { it.copy(shares = it.shares + 1) }
        Result.success(Unit)
    }

    override suspend fun addComment(postId: String, content: String): Result<Comment> = withContext(Dispatchers.IO) {
        val userId = client.auth.currentUserOrNull()?.id ?: "current_user"
        val comment = Comment(
            id = "comment_${System.currentTimeMillis()}",
            postId = postId,
            authorId = userId,
            content = content
        )

        updatePostMetricsLocally(postId) { it.copy(comments = it.comments + 1) }

        try {
            val created = client.postgrest["comments"].insert(comment).decodeSingle<Comment>()
            Result.success(created)
        } catch (e: Exception) {
            Result.success(comment)
        }
    }

    override fun recordInteraction(category: ContentCategory) {
        MLAnalyticsTracker.onExplicitInteraction(category, 0.35f)
        refreshFeed()
    }

    override fun recordDwellTime(post: Post, watchTimeMs: Long, durationMs: Long) {
        MLAnalyticsTracker.onPostDwellTime(post, watchTimeMs, durationMs)
        refreshFeed()
    }

    override fun getPost(postId: String): Result<Post> {
        val post = _homeFeed.value.find { it.id == postId }
            ?: _reelsFeed.value.find { it.id == postId }
            ?: _userPosts.value.find { it.id == postId }
        return if (post != null) Result.success(post) else Result.failure(Exception("Post not found"))
    }

    override fun getPostsByUser(userId: String): Result<List<Post>> {
        val posts = _userPosts.value.filter { it.authorId == userId }
        return Result.success(posts)
    }

    override fun searchPosts(query: String): Result<List<Post>> {
        val matches = (_homeFeed.value + _reelsFeed.value).filter {
            it.caption.contains(query, ignoreCase = true) || it.tags.any { tag -> tag.contains(query, ignoreCase = true) }
        }.distinctBy { it.id }
        return Result.success(matches)
    }

    override fun refreshFeed() {
        if (_homeFeed.value.isNotEmpty()) {
            _homeFeed.value = MLFeedRecommendationEngine.rankPostsML(_homeFeed.value)
            _trendingFeed.value = MLFeedRecommendationEngine.generateTrendingVelocityFeed(_homeFeed.value)
        }
        if (_reelsFeed.value.isNotEmpty()) {
            _reelsFeed.value = MLFeedRecommendationEngine.rankPostsML(_reelsFeed.value)
        }
    }

    private fun updatePostMetricsLocally(postId: String, update: (com.c2c.model.PostMetrics) -> com.c2c.model.PostMetrics) {
        _homeFeed.value = _homeFeed.value.map {
            if (it.id == postId) it.copy(metrics = update(it.metrics)) else it
        }
        _reelsFeed.value = _reelsFeed.value.map {
            if (it.id == postId) it.copy(metrics = update(it.metrics)) else it
        }
        _userPosts.value = _userPosts.value.map {
            if (it.id == postId) it.copy(metrics = update(it.metrics)) else it
        }
        _followingFeed.value = _followingFeed.value.map {
            if (it.id == postId) it.copy(metrics = update(it.metrics)) else it
        }
        _trendingFeed.value = _trendingFeed.value.map {
            if (it.id == postId) it.copy(metrics = update(it.metrics)) else it
        }
    }
}
