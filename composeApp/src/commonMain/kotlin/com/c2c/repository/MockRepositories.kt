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
    private val users = ConcurrentHashMap<String, User>()
    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser
    
    init {
        // Add demo users
        val demoUser = User(
            id = "demo_user_1",
            username = "alexcreator",
            displayName = "Alex Chen",
            email = "alex@c2c.app",
            phoneNumber = "+1234567890",
            dateOfBirth = LocalDate(1995, 6, 15),
            country = "US",
            bio = "Tech educator & builder 🚀 Sharing coding tips and project breakdowns",
            avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=alex",
            coverUrl = "https://picsum.photos/seed/tech/1200/400",
            reputationScore = ReputationScore(
                currentScore = 45_000,
                rank = CreatorRank.Gold,
                totalPositiveRP = 48_000,
                totalNegativeRP = 3_000
            ),
            followerCount = 12_500,
            followingCount = 342,
            postCount = 87,
            totalViews = 2_400_000,
            totalSaves = 15_600,
            isVerified = true,
            isIdentityVerified = true
        )
        users[demoUser.id] = demoUser
        users[demoUser.username] = demoUser
        users[demoUser.email] = demoUser
        
        val demoUser2 = User(
            id = "demo_user_2",
            username = "sarahcodes",
            displayName = "Sarah Kim",
            email = "sarah@c2c.app",
            phoneNumber = "+1234567891",
            dateOfBirth = LocalDate(1998, 3, 22),
            country = "CA",
            bio = "Mobile dev • Kotlin enthusiast • Building C2C 🌱",
            avatarUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=sarah",
            reputationScore = ReputationScore(
                currentScore = 8_500,
                rank = CreatorRank.Silver,
                totalPositiveRP = 9_200,
                totalNegativeRP = 700
            ),
            followerCount = 3_200,
            followingCount = 156,
            postCount = 43,
            totalViews = 480_000,
            totalSaves = 4_200,
            isVerified = false,
            isIdentityVerified = true
        )
        users[demoUser2.id] = demoUser2
        users[demoUser2.username] = demoUser2
        users[demoUser2.email] = demoUser2
        
        _currentUser.value = demoUser
    }
    
    override suspend fun register(user: User): Result<User> = withContext(Dispatchers.IO) {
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
    override val homeFeed: StateFlow<List<Post>> = _homeFeed
    override val userPosts: StateFlow<List<Post>> = _userPosts
    
    init {
        generateMockPosts()
    }
    
    private fun generateMockPosts() {
        val mockPosts = listOf(
            Post(
                id = "post_1",
                authorId = "demo_user_1",
                contentType = ContentType.ShortVideo,
                mediaUrls = listOf("https://picsum.photos/seed/video1/720/1280"),
                caption = "Just shipped a new feature using Kotlin Multiplatform! 🚀",
                category = ContentCategory.Technology,
                tags = listOf("kotlin", "kmp", "android", "ios", "mobiledev"),
                metrics = PostMetrics(views = 125_000, likes = 8_400, saves = 3_200, shares = 1_100, comments = 340, completionRate = 0.78f)
            ),
            Post(
                id = "post_2",
                authorId = "demo_user_2",
                contentType = ContentType.Image,
                mediaUrls = listOf("https://picsum.photos/seed/code2/720/1280"),
                caption = "Late night debugging session 🌙",
                category = ContentCategory.Education,
                tags = listOf("coding", "debugging", "programming", "kotlin"),
                metrics = PostMetrics(views = 45_000, likes = 3_200, saves = 1_800, shares = 450, comments = 180, completionRate = 0.92f)
            ),
            Post(
                id = "post_3",
                authorId = "demo_user_1",
                contentType = ContentType.ShortVideo,
                mediaUrls = listOf("https://picsum.photos/seed/video3/720/1280"),
                caption = "Compose Multiplatform 1.6 is here! 🎉",
                category = ContentCategory.Technology,
                tags = listOf("compose", "multiplatform", "kotlin", "material3"),
                metrics = PostMetrics(views = 89_000, likes = 6_100, saves = 2_500, shares = 890, comments = 210, completionRate = 0.82f)
            )
        )
        
        mockPosts.forEach { posts[it.id] = it }
        _homeFeed.value = mockPosts
        _userPosts.value = mockPosts.filter { it.authorId == "demo_user_1" }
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