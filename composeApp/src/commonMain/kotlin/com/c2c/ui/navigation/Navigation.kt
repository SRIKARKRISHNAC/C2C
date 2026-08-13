package com.c2c.ui.navigation

import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.c2c.ui.screen.*
import com.c2c.model.*
import kotlinx.datetime.LocalDate

@Composable
fun AppNavHost(
    currentUser: User?,
    onLoginSuccess: (User) -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()
    var currentUserVar by remember { mutableStateOf(currentUser) }
    
    // Mock Garden and Economy data
    val mockGarden = remember {
        BloomGarden(
            userId = currentUserVar?.id ?: "guest",
            blooms = listOf(
                Bloom(id = "1", creatorId = "c1", creatorUsername = "tech_guru", creatorRank = CreatorRank.Gold, seedType = SeedType.Save, growthStage = GrowthStage.Blooming),
                Bloom(id = "2", creatorId = "c2", creatorUsername = "art_vibes", creatorRank = CreatorRank.Silver, seedType = SeedType.FullRewatch, growthStage = GrowthStage.Growing)
            )
        )
    }
    
    val mockPackages = listOf(
        GemPackage("p1", "Starter", 99, 100),
        GemPackage("p2", "Popular", 249, 260, 10, true),
        GemPackage("p3", "Pro", 499, 550, 50)
    )

    NavHost(navController, startDestination = if (currentUserVar != null) "home" else "auth") {
        composable("auth") {
            AuthScreen(
                onLoginSuccess = { user ->
                    currentUserVar = user
                    onLoginSuccess(user)
                    navController.navigate("home") { popUpTo("auth") { inclusive = true } }
                },
                onSwitchToRegister = { },
                onSwitchToLogin = { }
            )
        }
        
        composable("home") {
            HomeScreen(
                onSearchClick = { navController.navigate("search") },
                onProfileClick = { navController.navigate("profile/${currentUserVar?.id}") },
                onCreatePostClick = { navController.navigate("create_post") },
                onPostClick = { post -> navController.navigate("post/${post.id}") }
            )
        }
        
        composable(
            route = "profile/{userId}",
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId") ?: ""
            val isOwnProfile = userId == currentUserVar?.id
            val profileUser = if (isOwnProfile) currentUserVar!! else generateMockUser(userId)
            
            ProfileScreen(
                user = profileUser,
                isOwnProfile = isOwnProfile,
                onBackClick = { navController.popBackStack() },
                onEditProfileClick = { navController.navigate("edit_profile") },
                onFollowClick = { /* TODO */ },
                onPostClick = { post -> navController.navigate("post/${post.id}") },
                onSettingsClick = { navController.navigate("settings") }
            )
        }
        
        composable("creator_dashboard") {
            CreatorDashboardScreen(
                reputationScore = currentUserVar?.reputationScore ?: ReputationScore(),
                earnings = CreatorEarnings(creatorId = currentUserVar?.id ?: ""),
                onBackClick = { navController.popBackStack() },
                onPayoutClick = { /* TODO */ }
            )
        }
        
        composable("search") {
            SearchScreen(onBackClick = { navController.popBackStack() })
        }
        
        composable("create_post") {
            CreatePostScreen(onBackClick = { navController.popBackStack() })
        }
        
        composable("post/{postId}") { backStackEntry ->
            val postId = backStackEntry.arguments?.getString("postId") ?: ""
            PostDetailScreen(post = generateMockPost(postId), onBackClick = { navController.popBackStack() })
        }
        
        composable("settings") {
            SettingsScreen(onBackClick = { navController.popBackStack() }, onLogout = {
                currentUserVar = null
                onLogout()
                navController.navigate("auth") { popUpTo(0) }
            })
        }
        
        composable("edit_profile") {
            EditProfileScreen(onBackClick = { navController.popBackStack() })
        }
        
        composable("garden") {
            GardenScreen(
                garden = mockGarden,
                onBackClick = { navController.popBackStack() },
                onShareClick = { /* TODO */ }
            )
        }
        
        composable("gems") {
            GemShopScreen(
                currentGems = 2450,
                packages = mockPackages,
                onBackClick = { navController.popBackStack() },
                onPurchaseClick = { /* TODO */ }
            )
        }
        
        composable("notifications") {
            NotificationsScreen(onBackClick = { navController.popBackStack() })
        }
    }
}

private fun generateMockUser(userId: String): User {
    return User(
        id = userId,
        username = "user_$userId",
        displayName = "User $userId",
        email = "user$userId@c2c.app",
        phoneNumber = "+1234567890",
        dateOfBirth = LocalDate(1995, 1, 1),
        country = "US",
        reputationScore = ReputationScore(currentScore = 5000, rank = CreatorRank.Silver),
        followerCount = 1000,
        followingCount = 500,
        postCount = 25
    )
}

private fun generateMockPost(postId: String): Post {
    return Post(
        id = postId,
        authorId = "creator_1",
        contentType = ContentType.ShortVideo,
        mediaUrls = listOf("https://picsum.photos/seed/$postId/720/1280"),
        caption = "This is a detailed view of post $postId",
        category = ContentCategory.Technology,
        tags = listOf("featured", "trending"),
        metrics = PostMetrics(views = 5000, likes = 120, saves = 45)
    )
}