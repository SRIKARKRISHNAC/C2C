package com.c2c.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import com.c2c.ui.screen.*
import com.c2c.model.*
import com.c2c.ui.component.C2CIconButton
import com.c2c.util.AudioPlayer
import kotlinx.datetime.LocalDate
import com.c2c.ui.viewmodel.*
import com.c2c.repository.*

@Composable
fun AppNavHost(
    currentUser: User?,
    audioPlayer: AudioPlayer,
    onLoginSuccess: (User) -> Unit,
    onLogout: () -> Unit
) {
    val userRepository = remember { SupabaseUserRepository() }
    val postRepository = remember { SupabasePostRepository() }
    val chatRepository = remember { SupabaseChatRepository() }
    val authViewModel = remember { AuthViewModel(userRepository) }
    val postViewModel = remember { PostViewModel(postRepository) }
    val chatViewModel: ChatViewModel = androidx.lifecycle.viewmodel.compose.viewModel {
        ChatViewModel(chatRepository, userRepository)
    }
    
    val navController = rememberNavController()
    var currentUserVar by remember { mutableStateOf(currentUser) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Sync currentUserVar with authViewModel and handle auto-navigation for persisted sessions
    val authUser by authViewModel.currentUser.collectAsState()
    LaunchedEffect(authUser?.id) { chatViewModel.bindUser(authUser?.id) }
    DisposableEffect(chatViewModel) { onDispose { chatViewModel.clearSession() } }
    LaunchedEffect(authUser, currentRoute) {
        currentUserVar = authUser
        if (authUser != null && currentRoute == "auth") {
            navController.navigate("home") {
                popUpTo("auth") { inclusive = true }
            }
        } else if (authUser == null && currentRoute != null && currentRoute != "auth") {
            navController.navigate("auth") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val mockGarden = remember {
        BloomGarden(
            userId = currentUserVar?.id ?: "guest",
            blooms = emptyList()
        )
    }
    
    val mockPackages = listOf(
        GemPackage("p1", "Starter", 99, 100),
        GemPackage("p2", "Popular", 249, 260, 10, true),
        GemPackage("p3", "Pro", 499, 550, 50)
    )

    val routesWithBottomBar = listOf("home", "chat", "garden")
    val shouldShowBottomBar = currentRoute in routesWithBottomBar

    Scaffold(
        containerColor = Color.Black,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (currentUserVar != null && shouldShowBottomBar) {
                C2CBottomBar(navController)
            }
        }
    ) { padding ->
        NavHost(
            navController, 
            startDestination = if (currentUserVar != null) "home" else "auth",
            modifier = Modifier.background(Color.Black)
        ) {
            composable("auth") {
                AuthScreen(
                    viewModel = authViewModel,
                    onLoginSuccess = { user ->
                        onLoginSuccess(user)
                        navController.navigate("home") { popUpTo("auth") { inclusive = true } }
                    }
                )
            }
            
            composable("home") {
                HomeScreen(
                    viewModel = postViewModel,
                    modifier = Modifier.padding(padding),
                    onSearchClick = { navController.navigate("search") },
                    onProfileClick = { userId -> 
                        val id = if(userId == "me") currentUserVar?.id else userId
                        navController.navigate("profile/$id") 
                    },
                    onNotificationsClick = { navController.navigate("notifications") },
                    onGemsClick = { navController.navigate("gems") },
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
                    onUserClick = { id -> navController.navigate("profile/$id") },
                    onGemsClick = { navController.navigate("gems") },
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
                CreatePostScreen(
                    currentUser = currentUserVar,
                    viewModel = postViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            
            composable("post/{postId}") { backStackEntry ->
                val postId = backStackEntry.arguments?.getString("postId") ?: ""
                val homePosts by postViewModel.homeFeed.collectAsState()
                val reelsPosts by postViewModel.reelsFeed.collectAsState()
                val userPosts by postViewModel.userPosts.collectAsState()
                
                val realPost = remember(postId, homePosts, reelsPosts, userPosts) {
                    homePosts.find { it.id == postId }
                        ?: reelsPosts.find { it.id == postId }
                        ?: userPosts.find { it.id == postId }
                        ?: generateMockPost(postId)
                }
                
                PostDetailScreen(post = realPost, onBackClick = { navController.popBackStack() })
            }
            
            composable("settings") {
                SettingsScreen(onBackClick = { navController.popBackStack() }, onLogout = {
                    chatViewModel.clearSession()
                    authViewModel.logout()
                    navController.navigate("auth") { popUpTo(0) { inclusive = true } }
                })
            }
            
            composable("edit_profile") {
                EditProfileScreen(
                    currentUser = currentUserVar,
                    viewModel = authViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            
            composable("garden") {
                GardenScreen(
                    modifier = Modifier.padding(padding),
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
            
            composable("chat") {
                ChatListScreen(
                    viewModel = chatViewModel,
                    onSignInClick = {
                        chatViewModel.clearSession()
                        authViewModel.logout()
                        navController.navigate("auth") { popUpTo(0) { inclusive = true } }
                    },
                    modifier = Modifier.padding(padding),
                    onChatClick = { userId -> navController.navigate("chat_detail/$userId") },
                    onProfileClick = { userId -> 
                        val id = if(userId == "me") currentUserVar?.id else userId
                        navController.navigate("profile/$id") 
                    },
                    onNotificationsClick = { navController.navigate("notifications") },
                    onGemsClick = { navController.navigate("gems") }
                )
            }

            composable(
                route = "chat_detail/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                ChatDetailScreen(
                    userId = userId,
                    viewModel = chatViewModel,
                    onSignInClick = {
                        chatViewModel.clearSession()
                        authViewModel.logout()
                        navController.navigate("auth") { popUpTo(0) { inclusive = true } }
                    },
                    onBackClick = { navController.popBackStack() },
                    playAudio = { audioName -> audioPlayer.playAsset("audio/$audioName") },
                )
            }

            composable("genre_selection") {
                GenreSelectionScreen(onBackClick = { navController.popBackStack() })
            }

            composable("reels") {
                ReelsScreen(
                    viewModel = postViewModel,
                    onProfileClick = { userId -> navController.navigate("profile/$userId") },
                    onCreateReelClick = { navController.navigate("create_post") },
                    onGemsClick = { navController.navigate("gems") },
                    onBackClick = { navController.popBackStack() },
                    onGenreSelectionClick = { navController.navigate("genre_selection") },
                    onPostClick = { post -> navController.navigate("post/${post.id}") }
                )
            }
        }
    }
}

@Composable
fun C2CBottomBar(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .navigationBarsPadding(),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                    )
                )
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .background(Color.Black.copy(alpha = 0.5f))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavItem(
                icon = Icons.Default.Home,
                selected = currentRoute == "home",
                onClick = { navController.navigate("home") { launchSingleTop = true } }
            )
            NavItem(
                icon = Icons.Default.ChatBubble,
                selected = currentRoute == "chat",
                onClick = { navController.navigate("chat") { launchSingleTop = true } }
            )
            
            Spacer(modifier = Modifier.width(56.dp))
            
            NavItem(
                icon = Icons.Default.Park,
                selected = currentRoute == "garden",
                onClick = { navController.navigate("garden") { launchSingleTop = true } }
            )
            NavItem(
                icon = Icons.Default.VideoLibrary,
                selected = currentRoute == "reels",
                onClick = { navController.navigate("reels") { launchSingleTop = true } }
            )
        }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(bottom = 8.dp)
        ) {
            Surface(
                modifier = Modifier
                    .size(56.dp)
                    .clickable { navController.navigate("create_post") },
                shape = CircleShape,
                color = Color(0xFF9575CD)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Create",
                    tint = Color.White,
                    modifier = Modifier.padding(10.dp).size(32.dp)
                )
            }
        }
    }
}

@Composable
fun RowScope.NavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    C2CIconButton(
        icon = icon,
        onClick = onClick,
        tint = if (selected) Color.White else Color.Gray,
        modifier = Modifier.size(32.dp)
    )
}

private fun generateMockUser(userId: String): User {
    return User(
        id = userId,
        username = userId.substringBefore("@"),
        displayName = userId.substringBefore("@"),
        email = if (userId.contains("@")) userId else "$userId@c2c.app",
        phoneNumber = "",
        dateOfBirth = LocalDate(2000, 1, 1),
        country = "IN",
        reputationScore = ReputationScore()
    )
}

private fun generateMockPost(postId: String): Post {
    return Post(
        id = postId,
        authorId = "Creator",
        contentType = ContentType.Image,
        mediaUrls = listOf("https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1080&q=80"),
        caption = "Post $postId",
        category = ContentCategory.Technology,
        tags = listOf("#c2c"),
        metrics = PostMetrics()
    )
}
