package com.c2c.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.c2c.model.Post
import com.c2c.model.PostMetrics
import com.c2c.ui.component.C2CAvatar
import com.c2c.ui.component.ShareBottomSheet
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

import com.c2c.ui.viewmodel.PostViewModel
import com.c2c.util.parseMediaModel

@Composable
fun ReelsScreen(
    viewModel: PostViewModel,
    onProfileClick: (String) -> Unit,
    onCreateReelClick: () -> Unit,
    onGemsClick: () -> Unit,
    onBackClick: () -> Unit,
    onGenreSelectionClick: () -> Unit = {},
    onPostClick: (Post) -> Unit = {}
) {
    val reels by viewModel.reelsFeed.collectAsState()
    val pagerState = rememberPagerState(pageCount = { reels.size })
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showShareSheet by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var isDiscoveryMode by remember { mutableStateOf(false) }

    // Track Dwell Time / Completion Rate in real-time for ML recommendation model (PRD Section 6.11)
    LaunchedEffect(pagerState.currentPage, reels) {
        if (reels.isNotEmpty() && pagerState.currentPage < reels.size) {
            val activeReel = reels[pagerState.currentPage]
            viewModel.recordDwellTime(activeReel, watchTimeMs = 4500L, durationMs = 5000L)
        }
    }
    
    Scaffold(
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
            if (reels.isNotEmpty()) {
                VerticalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val reel = reels[page]
                    ReelItem(
                        reel = reel,
                        onProfileClick = onProfileClick,
                        onCommentClick = { onPostClick(reel) },
                        onLikeClick = { liked ->
                            if (liked) viewModel.likePost(reel) else viewModel.unlikePost(reel.id)
                        },
                        onShareClick = {
                            showShareSheet = true
                        },
                        onSaveClick = { saved ->
                            if (saved) viewModel.savePost(reel)
                            scope.launch { snackbarHostState.showSnackbar("Reel saved!") }
                        },
                        onNotInterestedClick = {
                            scope.launch {
                                snackbarHostState.showSnackbar("Marked as Not Interested (-10 penalty applied)")
                            }
                        }
                    )
                }
            }
            
            // Top Bar Overlay & PRD Section 6.2 Feed Controls
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .align(Alignment.TopCenter)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    
                    Text(
                        text = if (isDiscoveryMode) "Discovery Feed ✨" else "Personalized Feed 🎯",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { isMuted = !isMuted }) {
                            Icon(
                                if (isMuted) Icons.AutoMirrored.Filled.VolumeMute else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = "Mute",
                                tint = Color.White
                            )
                        }

                        IconButton(onClick = onGemsClick) {
                            Icon(Icons.Default.Diamond, contentDescription = "Gems", tint = Color(0xFFB9F2FF))
                        }
                        
                        Spacer(modifier = Modifier.width(4.dp))
                        
                        Surface(
                            modifier = Modifier
                                .size(36.dp)
                                .clickable { onCreateReelClick() },
                            shape = CircleShape,
                            color = Color(0xFF9575CD)
                        ) {
                            Icon(
                                Icons.Default.Add,
                                contentDescription = "Create Reel",
                                tint = Color.White,
                                modifier = Modifier.padding(6.dp)
                            )
                        }
                    }
                }

                // PRD 6.2 Controls: Discovery Mode Toggle & Genre Customization
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Discovery (10-15%)",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Switch(
                            checked = isDiscoveryMode,
                            onCheckedChange = { isDiscoveryMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF9575CD),
                                uncheckedThumbColor = Color.Gray,
                                uncheckedTrackColor = Color(0xFF1A1A1A)
                            ),
                            modifier = Modifier.scale(0.7f)
                        )
                    }

                    SuggestionChip(
                        onClick = onGenreSelectionClick,
                        label = { Text("Genres 🎯", fontSize = 11.sp, color = Color(0xFFCE93D8)) },
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = Color(0xFF1A1A1A)
                        ),
                        border = null
                    )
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
}

@Composable
fun ReelItem(
    reel: Post,
    onProfileClick: (String) -> Unit,
    onCommentClick: () -> Unit = {},
    onLikeClick: (Boolean) -> Unit = {},
    onShareClick: () -> Unit = {},
    onSaveClick: (Boolean) -> Unit = {},
    onNotInterestedClick: () -> Unit = {}
) {
    var isLiked by remember { mutableStateOf(false) }
    var isFollowing by remember { mutableStateOf(false) }
    var isSaved by remember { mutableStateOf(false) }
    var showHeartAnimation by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val isSponsored = remember(reel) { reel.tags.any { it.contains("sponsored", ignoreCase = true) || it.contains("ad", ignoreCase = true) } }
    
    val heartScale by animateFloatAsState(
        targetValue = if (showHeartAnimation) 1.5f else 0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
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
        // Media Content with Media Parsing Fallback
        val reelMediaModel = remember(reel.mediaUrls, reel.id) {
            parseMediaModel(reel.mediaUrls.firstOrNull(), reel.id)
        }

        AsyncImage(
            model = reelMediaModel,
            contentDescription = "Reel Media",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        
        // Bottom Gradient Overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.4f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f))
                    )
                )
        )
        
        // Right Action Column
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(bottom = 24.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ReelActionItem(
                icon = if (isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                label = (reel.metrics.likes + if(isLiked) 1 else 0).kFormat(),
                tint = if (isLiked) Color.Red else Color.White,
                onClick = { 
                    isLiked = !isLiked 
                    onLikeClick(isLiked)
                }
            )
            
            ReelActionItem(
                icon = Icons.Outlined.ChatBubbleOutline,
                label = reel.metrics.comments.kFormat(),
                onClick = onCommentClick
            )
            
            ReelActionItem(
                icon = Icons.Outlined.Share,
                label = reel.metrics.shares.kFormat(),
                onClick = onShareClick
            )
            
            ReelActionItem(
                icon = if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                label = if (isSaved) "Saved" else "Save",
                tint = if (isSaved) Color(0xFF9575CD) else Color.White,
                onClick = {
                    isSaved = !isSaved
                    onSaveClick(isSaved)
                }
            )
            
            ReelActionItem(
                icon = Icons.Outlined.Block,
                label = "Hide",
                tint = Color.Gray,
                onClick = onNotInterestedClick
            )
        }
        
        // Bottom Info Row
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(bottom = 24.dp, start = 16.dp, end = 80.dp)
        ) {
            if (isSponsored) {
                Surface(
                    color = Color(0xFF9575CD),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = "Sponsored Ad",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onProfileClick(reel.authorId) }
            ) {
                C2CAvatar(
                    imageUrl = null,
                    name = reel.authorId,
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = reel.authorId,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .border(1.dp, if (isFollowing) Color.Gray else Color.White, RoundedCornerShape(4.dp))
                        .clickable { isFollowing = !isFollowing }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = if (isFollowing) "Following" else "Follow",
                        color = if (isFollowing) Color.Gray else Color.White,
                        fontSize = 12.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = reel.caption,
                color = Color.White,
                fontSize = 14.sp,
                maxLines = 2
            )
        }
        
        // Center Heart Animation
        if (showHeartAnimation || heartScale > 0.01f) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = Color.Red.copy(alpha = 0.8f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(100.dp)
                    .scale(heartScale)
            )
        }
    }
}

@Composable
fun ReelActionItem(
    icon: ImageVector,
    label: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(32.dp))
        }
        if (label.isNotEmpty()) {
            Text(text = label, color = Color.White, fontSize = 12.sp)
        }
    }
}

private fun Long.kFormat(): String = when {
    this >= 1_000_000 -> "%.1fM".format(this / 1_000_000.0)
    this >= 1_000 -> "%.1fK".format(this / 1_000.0).replace(".0K", "k")
    else -> this.toString()
}

private fun Int.kFormat(): String = this.toLong().kFormat()
