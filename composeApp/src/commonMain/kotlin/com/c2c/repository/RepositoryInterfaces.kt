package com.c2c.repository

import com.c2c.model.BloomGarden
import com.c2c.model.Post
import com.c2c.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface UserRepository {
    val currentUser: StateFlow<User?>
    suspend fun register(user: User, password: String): Result<User>
    suspend fun login(email: String, password: String): Result<User>
    suspend fun logout()
    suspend fun updateProfile(user: User): Result<User>
    suspend fun followUser(targetUserId: String): Result<Unit>
    suspend fun unfollowUser(targetUserId: String): Result<Unit>
    fun getUser(userId: String): Result<User>
    fun searchUsers(query: String): Result<List<User>>
    suspend fun getChatParticipants(): Result<List<com.c2c.model.ChatParticipant>>
}

interface PostRepository {
    val homeFeed: StateFlow<List<Post>>
    val userPosts: StateFlow<List<Post>>
    val reelsFeed: StateFlow<List<Post>>
    val followingFeed: StateFlow<List<Post>>
    val trendingFeed: StateFlow<List<Post>>
    suspend fun createPost(post: Post): Result<Post>
    suspend fun likePost(postId: String): Result<Unit>
    suspend fun unlikePost(postId: String): Result<Unit>
    suspend fun savePost(postId: String): Result<Unit>
    suspend fun unsavePost(postId: String): Result<Unit>
    suspend fun sharePost(postId: String): Result<Unit>
    suspend fun addComment(postId: String, content: String): Result<com.c2c.model.Comment>
    fun getPost(postId: String): Result<Post>
    fun getPostsByUser(userId: String): Result<List<Post>>
    fun searchPosts(query: String): Result<List<Post>>
    fun refreshFeed()
    fun recordInteraction(category: com.c2c.model.ContentCategory)
    fun recordDwellTime(post: Post, watchTimeMs: Long, durationMs: Long)
}

interface ReputationRepository {
    val userReputation: StateFlow<com.c2c.model.ReputationScore>
    suspend fun applyPositiveAction(action: com.c2c.model.RPAction, sourcePostId: String?): Result<com.c2c.model.ReputationScore>
    suspend fun applyViolation(violationType: com.c2c.model.ViolationType, description: String): Result<com.c2c.model.ReputationScore>
    suspend fun appealViolation(violationId: String, approved: Boolean): Result<com.c2c.model.ReputationScore>
    fun getReputationHistory(): Result<List<com.c2c.model.RPEvent>>
    fun getViolationHistory(): Result<List<com.c2c.model.Violation>>
}

interface BloomRepository {
    val userGarden: StateFlow<BloomGarden>
    suspend fun plantBloom(creatorId: String, creatorUsername: String, creatorRank: com.c2c.model.CreatorRank, seedType: com.c2c.model.SeedType): Result<BloomGarden>
    suspend fun recordInteraction(creatorId: String): Result<BloomGarden>
    fun getFriendGarden(friendId: String): Result<BloomGarden>
}

interface EconomyRepository {
    val userGems: StateFlow<Int>
    val creatorEarnings: StateFlow<com.c2c.model.CreatorEarnings>
    val gemPackages: StateFlow<List<com.c2c.model.GemPackage>>
    suspend fun purchaseGems(packageId: String): Result<com.c2c.model.GemTransaction>
    suspend fun giftGems(creatorId: String, amount: Int): Result<com.c2c.model.GemTransaction>
    suspend fun requestPayout(amount: Double): Result<com.c2c.model.PayoutRecord>
    fun getTransactionHistory(): Result<List<com.c2c.model.GemTransaction>>
}

interface ChatRepository {
    val state: StateFlow<com.c2c.model.ChatSessionState>
    fun startSession(userId: String)
    fun stopSession()
    suspend fun refresh(): Result<Unit>
    suspend fun sendMessage(messageId: String, receiverId: String, content: String): Result<Unit>
    suspend fun sendMediaMessage(
        messageId: String,
        receiverId: String,
        content: String,
        mediaUrl: String,
        mediaType: String,
        viewMode: String
    ): Result<Unit>
    suspend fun updateMessageViewCount(messageId: String, newViewCount: Int, isExpired: Boolean): Result<Unit>
    suspend fun markRead(peerId: String, messageIds: List<String>): Result<Unit>
}
