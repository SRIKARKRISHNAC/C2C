package com.c2c.repository

import com.c2c.model.*
import com.c2c.util.BloomEngine
import com.c2c.util.ReputationCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import java.util.concurrent.ConcurrentHashMap

class MockUserRepository : UserRepository {
    override suspend fun getChatParticipants(): Result<List<ChatParticipant>> = Result.success(
        users.values.filter { it.id != currentUser.value?.id }.map {
            ChatParticipant(it.id, it.username, it.displayName, it.avatarUrl)
        }
    )
    private val users = ConcurrentHashMap<String, User>()
    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser
    
    init {
        // Starts with no pre-logged-in users. Real users must Sign Up or Log In!
        _currentUser.value = null
    }
    
    override suspend fun register(user: User, password: String): Result<User> = withContext(Dispatchers.IO) {
        if (users.containsKey(user.username) || users.containsKey(user.email)) {
            Result.failure(IllegalArgumentException("Username or email already exists"))
        } else {
            users[user.id] = user
            users[user.username] = user
            users[user.email] = user
            _currentUser.value = user
            Result.success(user)
        }
    }
    
    override suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        val user = users[email] ?: users.values.firstOrNull { it.email == email }
        return@withContext if (user != null) {
            _currentUser.value = user
            Result.success(user)
        } else {
            Result.failure(IllegalArgumentException("Invalid credentials"))
        }
    }
    
    override suspend fun logout() = withContext(Dispatchers.IO) {
        _currentUser.value = null
    }
    
    override suspend fun updateProfile(user: User): Result<User> = withContext(Dispatchers.IO) {
        users[user.id] = user
        users[user.username] = user
        _currentUser.value = user
        Result.success(user)
    }
    
    override suspend fun followUser(targetUserId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val current = _currentUser.value ?: return@withContext Result.failure(IllegalStateException("Not logged in"))
        val target = users[targetUserId] ?: return@withContext Result.failure(IllegalArgumentException("User not found"))
        
        val updatedCurrent = current.copy(
            followingCount = current.followingCount + 1
        )
        val updatedTarget = target.copy(
            followerCount = target.followerCount + 1
        )
        
        users[current.id] = updatedCurrent
        users[target.id] = updatedTarget
        _currentUser.value = updatedCurrent
        
        Result.success(Unit)
    }
    
    override suspend fun unfollowUser(targetUserId: String): Result<Unit> = withContext(Dispatchers.IO) {
        val current = _currentUser.value ?: return@withContext Result.failure(IllegalStateException("Not logged in"))
        val target = users[targetUserId] ?: return@withContext Result.failure(IllegalArgumentException("User not found"))
        
        val updatedCurrent = current.copy(
            followingCount = maxOf(0, current.followingCount - 1)
        )
        val updatedTarget = target.copy(
            followerCount = maxOf(0, target.followerCount - 1)
        )
        
        users[current.id] = updatedCurrent
        users[target.id] = updatedTarget
        _currentUser.value = updatedCurrent
        
        Result.success(Unit)
    }
    
    override fun getUser(userId: String): Result<User> = Result.success(users[userId] ?: users.values.first())
    
    override fun searchUsers(query: String): Result<List<User>> = Result.success(
        users.values
            .filter { it.username.contains(query, ignoreCase = true) || it.displayName.contains(query, ignoreCase = true) }
            .distinctBy { it.id }
            .take(20)
            .toList()
    )
}

class MockPostRepository : PostRepository {
    private val posts = ConcurrentHashMap<String, Post>()
    private val _homeFeed = MutableStateFlow<List<Post>>(emptyList())
    private val _userPosts = MutableStateFlow<List<Post>>(emptyList())
    private val _reelsFeed = MutableStateFlow<List<Post>>(emptyList())
    private val _followingFeed = MutableStateFlow<List<Post>>(emptyList())
    private val _trendingFeed = MutableStateFlow<List<Post>>(emptyList())

    override val homeFeed: StateFlow<List<Post>> = _homeFeed
    override val userPosts: StateFlow<List<Post>> = _userPosts
    override val reelsFeed: StateFlow<List<Post>> = _reelsFeed
    override val followingFeed: StateFlow<List<Post>> = _followingFeed
    override val trendingFeed: StateFlow<List<Post>> = _trendingFeed

    override fun recordInteraction(category: ContentCategory) {
        com.c2c.util.FeedRecommendationEngine.recordCategoryInteraction(category)
        refreshFeed()
    }

    override fun recordDwellTime(post: Post, watchTimeMs: Long, durationMs: Long) {
        com.c2c.util.MLAnalyticsTracker.onPostDwellTime(post, watchTimeMs, durationMs)
        refreshFeed()
    }
    
    init {
        generateMockPosts()
    }
    
    private fun generateMockPosts() {
        _homeFeed.value = emptyList()
        _userPosts.value = emptyList()
    }
    
    override suspend fun createPost(post: Post): Result<Post> = withContext(Dispatchers.IO) {
        posts[post.id] = post
        _homeFeed.value = (_homeFeed.value + post).take(50)
        _userPosts.value = (_userPosts.value + post).take(50)
        Result.success(post)
    }
    
    override suspend fun likePost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        posts[postId]?.let { post ->
            val updated = post.copy(metrics = post.metrics.copy(likes = post.metrics.likes + 1))
            posts[postId] = updated
            updateFeed(postId, updated)
            Result.success(Unit)
        } ?: Result.failure(IllegalArgumentException("Post not found"))
    }
    
    override suspend fun unlikePost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        posts[postId]?.let { post ->
            val updated = post.copy(metrics = post.metrics.copy(likes = maxOf(0, post.metrics.likes - 1)))
            posts[postId] = updated
            updateFeed(postId, updated)
            Result.success(Unit)
        } ?: Result.failure(IllegalArgumentException("Post not found"))
    }
    
    override suspend fun savePost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        posts[postId]?.let { post ->
            val updated = post.copy(metrics = post.metrics.copy(saves = post.metrics.saves + 1))
            posts[postId] = updated
            updateFeed(postId, updated)
            Result.success(Unit)
        } ?: Result.failure(IllegalArgumentException("Post not found"))
    }
    
    override suspend fun unsavePost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        posts[postId]?.let { post ->
            val updated = post.copy(metrics = post.metrics.copy(saves = maxOf(0, post.metrics.saves - 1)))
            posts[postId] = updated
            updateFeed(postId, updated)
            Result.success(Unit)
        } ?: Result.failure(IllegalArgumentException("Post not found"))
    }
    
    override suspend fun sharePost(postId: String): Result<Unit> = withContext(Dispatchers.IO) {
        posts[postId]?.let { post ->
            val updated = post.copy(metrics = post.metrics.copy(shares = post.metrics.shares + 1))
            posts[postId] = updated
            updateFeed(postId, updated)
            Result.success(Unit)
        } ?: Result.failure(IllegalArgumentException("Post not found"))
    }
    
    override suspend fun addComment(postId: String, content: String): Result<Comment> = withContext(Dispatchers.IO) {
        val comment = Comment(
            id = "comment_${System.currentTimeMillis()}",
            postId = postId,
            authorId = "current_user",
            content = content
        )
        posts[postId]?.let { post ->
            val updated = post.copy(metrics = post.metrics.copy(comments = post.metrics.comments + 1))
            posts[postId] = updated
            updateFeed(postId, updated)
            Result.success(comment)
        } ?: Result.failure(IllegalArgumentException("Post not found"))
    }
    
    private fun updateFeed(postId: String, updated: Post) {
        _homeFeed.value = _homeFeed.value.map { if (it.id == postId) updated else it }
        _userPosts.value = _userPosts.value.map { if (it.id == postId) updated else it }
    }
    
    override fun getPost(postId: String): Result<Post> = Result.success(posts[postId]!!)
    
    override fun getPostsByUser(userId: String): Result<List<Post>> = Result.success(
        posts.values.filter { it.authorId == userId }.toList()
    )
    
    override fun searchPosts(query: String): Result<List<Post>> = Result.success(
        posts.values.filter { it.caption.contains(query, ignoreCase = true) || it.tags.any { it.contains(query, ignoreCase = true) } }.take(20).toList()
    )
    
    override fun refreshFeed() {
    }
}

class MockReputationRepository(private val userRepository: UserRepository) : ReputationRepository {
    private val _userReputation = MutableStateFlow<ReputationScore>(ReputationScore())
    override val userReputation: StateFlow<ReputationScore> = _userReputation
    
    init {
        userRepository.currentUser
            .onEach { user ->
                user?.let { _userReputation.value = it.reputationScore }
            }
            .launchIn(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Main))
    }
    
    override suspend fun applyPositiveAction(action: RPAction, sourcePostId: String?): Result<ReputationScore> = withContext(Dispatchers.IO) {
        val current = _userReputation.value
        val updated = ReputationCalculator.applyPositiveAction(current, action, sourcePostId)
        _userReputation.value = updated
        userRepository.currentUser.value?.let { user ->
            userRepository.updateProfile(user.copy(reputationScore = updated))
        }
        Result.success(updated)
    }
    
    override suspend fun applyViolation(violationType: ViolationType, description: String): Result<ReputationScore> = withContext(Dispatchers.IO) {
        val current = _userReputation.value
        val updated = ReputationCalculator.applyViolation(current, violationType, description)
        _userReputation.value = updated
        userRepository.currentUser.value?.let { user ->
            userRepository.updateProfile(user.copy(reputationScore = updated))
        }
        Result.success(updated)
    }
    
    override suspend fun appealViolation(violationId: String, approved: Boolean): Result<ReputationScore> = withContext(Dispatchers.IO) {
        val current = _userReputation.value
        val updated = ReputationCalculator.appealViolation(current, violationId, approved)
        _userReputation.value = updated
        userRepository.currentUser.value?.let { user ->
            userRepository.updateProfile(user.copy(reputationScore = updated))
        }
        Result.success(updated)
    }
    
    override fun getReputationHistory(): Result<List<RPEvent>> = Result.success(_userReputation.value.rpHistory)
    
    override fun getViolationHistory(): Result<List<Violation>> = Result.success(_userReputation.value.violationHistory)
}

class MockBloomRepository : BloomRepository {
    private val _userGarden = MutableStateFlow<BloomGarden>(BloomGarden(userId = "current_user"))
    override val userGarden: StateFlow<BloomGarden> = _userGarden
    
    override suspend fun plantBloom(creatorId: String, creatorUsername: String, creatorRank: CreatorRank, seedType: SeedType): Result<BloomGarden> = withContext(Dispatchers.IO) {
        val current = _userGarden.value
        val updated = BloomEngine.plantBloom(current, creatorId, creatorUsername, creatorRank, seedType)
        _userGarden.value = updated
        Result.success(updated)
    }
    
    override suspend fun recordInteraction(creatorId: String): Result<BloomGarden> = withContext(Dispatchers.IO) {
        val current = _userGarden.value
        val updated = BloomEngine.recordInteraction(current, creatorId)
        _userGarden.value = updated
        Result.success(updated)
    }
    
    override fun getFriendGarden(friendId: String): Result<BloomGarden> = Result.success(
        BloomGarden(userId = friendId)
    )
}

class MockEconomyRepository : EconomyRepository {
    private val _userGems = MutableStateFlow(2_450)
    private val _creatorEarnings = MutableStateFlow(CreatorEarnings(
        creatorId = "demo_user_1",
        totalGemsReceived = 125_000,
        totalInrEarned = 87_500.0,
        pendingPayout = 12_500.0
    ))
    private val _gemPackages = MutableStateFlow(listOf(
        GemPackage("pkg_1", "Starter", 99, 100),
        GemPackage("pkg_2", "Popular", 249, 260, 10, true),
        GemPackage("pkg_3", "Pro", 499, 550, 50),
        GemPackage("pkg_4", "Legend", 999, 1200, 200)
    ))
    
    override val userGems: StateFlow<Int> = _userGems
    override val creatorEarnings: StateFlow<CreatorEarnings> = _creatorEarnings
    override val gemPackages: StateFlow<List<GemPackage>> = _gemPackages
    
    override suspend fun purchaseGems(packageId: String): Result<GemTransaction> = withContext(Dispatchers.IO) {
        val pkg = _gemPackages.value.find { it.id == packageId } ?: return@withContext Result.failure(IllegalArgumentException("Package not found"))
        val transaction = GemTransaction(
            id = "txn_${System.currentTimeMillis()}",
            userId = "current_user",
            creatorId = null,
            type = TransactionType.Purchase,
            amount = pkg.totalGems,
            priceInr = pkg.priceInr,
            status = TransactionStatus.Completed
        )
        _userGems.value += pkg.totalGems
        Result.success(transaction)
    }
    
    override suspend fun giftGems(creatorId: String, amount: Int): Result<GemTransaction> = withContext(Dispatchers.IO) {
        if (_userGems.value < amount) return@withContext Result.failure(IllegalArgumentException("Insufficient gems"))
        val transaction = GemTransaction(
            id = "txn_${System.currentTimeMillis()}",
            userId = "current_user",
            creatorId = creatorId,
            type = TransactionType.Gift,
            amount = amount,
            priceInr = amount, // 1 gem = 1 INR base
            status = TransactionStatus.Completed
        )
        _userGems.value -= amount
        Result.success(transaction)
    }
    
    override suspend fun requestPayout(amount: Double): Result<PayoutRecord> = withContext(Dispatchers.IO) {
        val earnings = _creatorEarnings.value
        if (earnings.pendingPayout < amount) return@withContext Result.failure(IllegalArgumentException("Insufficient balance"))
        val record = PayoutRecord(
            id = "payout_${System.currentTimeMillis()}",
            amountInr = amount,
            gemsConverted = amount.toLong(),
            status = PayoutStatus.Processing
        )
        _creatorEarnings.value = earnings.copy(pendingPayout = earnings.pendingPayout - amount)
        Result.success(record)
    }
    
    override fun getTransactionHistory(): Result<List<GemTransaction>> = Result.success(emptyList())
}
