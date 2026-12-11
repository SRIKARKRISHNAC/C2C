package com.c2c.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.c2c.model.*
import com.c2c.ui.component.*
import com.c2c.ui.component.ShareBottomSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import com.c2c.ui.viewmodel.PostViewModel
import com.c2c.util.parseMediaModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: PostViewModel,
    modifier: Modifier = Modifier,
    onSearchClick: () -> Unit,
    onProfileClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onGemsClick: () -> Unit,
    onPostClick: (Post) -> Unit
) {
    val forYouPosts by viewModel.homeFeed.collectAsState()
    val followingPosts by viewModel.followingFeed.collectAsState()
    val trendingPosts by viewModel.trendingFeed.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()

    val displayPosts = when (selectedTab) {
        1 -> followingPosts
        2 -> trendingPosts
        else -> forYouPosts
    }

    val pulses = remember { generateMockPulses() }
    var selectedPulse by remember { mutableStateOf<Pulse?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showShareSheet by remember { mutableStateOf(false) }
    
    Scaffold(
        modifier = modifier,
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            C2CTopAppBar(
                onProfileClick = { onProfileClick("me") },
                onNotificationsClick = onNotificationsClick,
                onGemsClick = onGemsClick
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
        ) {
            // Daily Pulses
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(pulses) { pulse ->
                    PulseItem(pulse = pulse, onClick = { selectedPulse = pulse })
                }
            }

            // Feed Pipeline Tab Selector (For You ML, Following, Trending Velocity)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 6.dp)
                    .background(Color(0xFF1A1A1A), RoundedCornerShape(16.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                val tabs = listOf("For You ✨", "Following 👥", "Trending 🔥")
                tabs.forEachIndexed { index, label ->
                    val isSelected = selectedTab == index
                    Surface(
                        onClick = { viewModel.setFeedTab(index) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) Color(0xFF9575CD) else Color.Transparent,
                        modifier = Modifier.weight(1f).height(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = label,
                                color = if (isSelected) Color.White else Color.Gray,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
            
            C2CSearchBar(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 6.dp),
                onSearchClick = onSearchClick
            )
            
            if (displayPosts.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color(0xFF9575CD))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Curating personalized feed...", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    items(displayPosts) { post ->
                        // Record dwell time signal when item becomes visible
                        LaunchedEffect(post.id) {
                            viewModel.recordDwellTime(post, 2500L)
                        }
                        PostCard(
                            post = post, 
                            onClick = { onPostClick(post) },
                            onUserClick = { onProfileClick(post.authorId) },
                            onLikeClick = { liked ->
                                if (liked) viewModel.likePost(post) else viewModel.unlikePost(post.id)
                            },
                            onShareClick = {
                                showShareSheet = true
                            },
                            onSaveClick = { saved ->
                                if (saved) viewModel.savePost(post)
                                scope.launch { 
                                    snackbarHostState.showSnackbar(if (saved) "Post saved!" else "Post removed from saves") 
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    if (showShareSheet) {
        ShareBottomSheet(
            onDismiss = { showShareSheet = false },
            onShareToUser = { target ->
                scope.launch {
                    snackbarHostState.showSnackbar("Shared to $target")
                }
            }
        )
    }
    
    // Pulse Overlay
    if (selectedPulse != null) {
        val initialIndex = pulses.indexOf(selectedPulse)
        Dialog(
            onDismissRequest = { selectedPulse = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            PulseOverlay(
                pulses = pulses,
                initialIndex = initialIndex,
                onDismiss = { selectedPulse = null }
            )
        }
    }
}

@Composable
fun PulseItem(pulse: Pulse, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(Color(0xFFCE93D8), Color(0xFF00C853))),
                    shape = CircleShape
                )
                .padding(4.dp)
        ) {
            C2CAvatar(
                imageUrl = pulse.avatarUrl,
                name = pulse.username,
                modifier = Modifier.fillMaxSize()
            )
            if (pulse.id == "my_pulse") {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00C853))
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = pulse.username,
            color = Color.White,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(64.dp),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PostCard(
    post: Post,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onUserClick: () -> Unit,
    onLikeClick: (Boolean) -> Unit = {},
    onShareClick: () -> Unit = {},
    onSaveClick: (Boolean) -> Unit = {}
) {
    var isLiked by remember { mutableStateOf(false) }
    var isSaved by remember { mutableStateOf(false) }
    var showHeartAnimation by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    
    val heartScale by animateFloatAsState(
        targetValue = if (showHeartAnimation) 1.5f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth().clickable { onClick() },
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // User Header & Sponsored Badge
                val isSponsored = post.tags.any { it.contains("sponsored", ignoreCase = true) || it.contains("ad", ignoreCase = true) }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onUserClick() }
                ) {
                    C2CAvatar(
                        imageUrl = null,
                        name = post.authorId,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isSponsored) post.authorId else "ft.${post.authorId}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (isSponsored) {
                            Text(
                                text = "Sponsored • Promoted",
                                color = Color(0xFFCE93D8),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    text = post.caption,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Image with Double-Tap & Media Parsing Fallback
                val mediaModel = remember(post.mediaUrls, post.id) {
                    parseMediaModel(post.mediaUrls.firstOrNull(), post.id)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { onClick() },
                                onDoubleTap = {
                                    if (!isLiked) {
                                        isLiked = true
                                        onLikeClick(true)
                                    }
                                    coroutineScope.launch {
                                        showHeartAnimation = true
                                        delay(800)
                                        showHeartAnimation = false
                                    }
                                }
                            )
                        }
                ) {
                    AsyncImage(
                        model = mediaModel,
                        contentDescription = "Post Media",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    
                    if (showHeartAnimation || heartScale > 0.01f) {
                        Icon(
                            imageVector = Icons.Default.Favorite,
                            contentDescription = null,
                            tint = Color.Red.copy(alpha = 0.8f),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(80.dp)
                                .scale(heartScale)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "${(post.metrics.likes + if(isLiked) 1 else 0).kFormat()} Likes  ${post.metrics.comments.kFormat()} Comments",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp).clickable { onClick() }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            C2CIconButton(
                icon = if (isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                tint = if (isLiked) Color.Red else Color.White,
                onClick = { 
                    isLiked = !isLiked 
                    onLikeClick(isLiked)
                },
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF2A2A2A))
                    .clickable { onClick() }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(text = "Comment....", color = Color.Gray, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            C2CIconButton(
                icon = Icons.Outlined.Share,
                onClick = onShareClick,
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            C2CIconButton(
                icon = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                tint = Color.White,
                onClick = { 
                    isSaved = !isSaved 
                    onSaveClick(isSaved)
                },
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun PulseOverlay(pulses: List<Pulse>, initialIndex: Int, onDismiss: () -> Unit) {
    var currentIndex by remember { mutableStateOf(initialIndex) }
    val pulse = pulses[currentIndex]
    var hasBoosted by remember(currentIndex) { mutableStateOf(false) }
    var boostBloomCount by remember(currentIndex) { mutableStateOf(0) }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(currentIndex) {
                detectTapGestures { offset ->
                    if (offset.x < size.width / 3) {
                        if (currentIndex > 0) currentIndex-- else onDismiss()
                    } else if (offset.x > size.width * 2 / 3) {
                        if (currentIndex < pulses.size - 1) currentIndex++ else onDismiss()
                    }
                }
            }
    ) {
        AsyncImage(
            model = pulse.mediaUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        
        // Gradient overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.5f), Color.Transparent, Color.Black.copy(alpha = 0.7f))
                    )
                )
        )
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                C2CAvatar(imageUrl = pulse.avatarUrl, name = pulse.username, modifier = Modifier.size(40.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = pulse.username, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(text = "2 hours ago", color = Color.Gray, fontSize = 12.sp)
                }
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            Text(
                text = pulse.status,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Boost Bloom Button
            Button(
                onClick = { 
                    if (!hasBoosted) {
                        boostBloomCount++
                        hasBoosted = true
                    }
                },
                enabled = !hasBoosted,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .height(56.dp)
                    .fillMaxWidth(0.7f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (hasBoosted) Color.Gray else Color(0xFF9575CD)
                ),
                shape = RoundedCornerShape(28.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Park, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasBoosted) "Boosted!" else "Boost Bloom (${boostBloomCount})", 
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        
        // Page Indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp)
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            repeat(pulses.size) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(if (index == currentIndex) Color.White else Color.White.copy(alpha = 0.3f))
                )
            }
        }
    }
}

data class Pulse(
    val id: String,
    val username: String,
    val avatarUrl: String?,
    val mediaUrl: String,
    val status: String
)

private fun generateMockPulses(): List<Pulse> = listOf(
    Pulse("my_pulse", "Your Pulse", null, "", "Share a daily update with your audience! ✨")
)

private fun Long.kFormat(): String = when {
    this >= 1_000_000 -> "%.1fM".format(this / 1_000_000.0)
    this >= 1_000 -> "%.1fK".format(this / 1_000.0).replace(".0K", "k")
    else -> this.toString()
}

private fun Int.kFormat(): String = this.toLong().kFormat()
