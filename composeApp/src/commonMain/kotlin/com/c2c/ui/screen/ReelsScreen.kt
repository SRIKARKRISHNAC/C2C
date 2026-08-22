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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ReelsScreen(
    onProfileClick: (String) -> Unit,
    onCreateReelClick: () -> Unit,
    onGemsClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val reels = remember { generateMockReels() }
    val pagerState = rememberPagerState(pageCount = { reels.size })
    
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            ReelItem(
                reel = reels[page],
                onProfileClick = onProfileClick
            )
        }
        
        // Top Bar Overlay
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            
            Text(
                text = "Reels",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onGemsClick) {
                    Icon(Icons.Default.Diamond, contentDescription = "Gems", tint = Color(0xFFB9F2FF))
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clickable { onCreateReelClick() },
                    shape = CircleShape,
                    color = Color(0xFF9575CD)
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Create Reel",
                        tint = Color.White,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ReelItem(
    reel: Post,
    onProfileClick: (String) -> Unit
) {
    var isLiked by remember { mutableStateOf(false) }
    var isFollowing by remember { mutableStateOf(false) }
    var showHeartAnimation by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    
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
                        isLiked = true
                        coroutineScope.launch {
                            showHeartAnimation = true
                            delay(800)
                            showHeartAnimation = false
                        }
                    }
                )
            }
    ) {
        // Media Content
        AsyncImage(
            model = reel.mediaUrls.firstOrNull(),
            contentDescription = null,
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
                label = reel.metrics.likes.kFormat(),
                tint = if (isLiked) Color.Red else Color.White,
                onClick = { isLiked = !isLiked }
            )
            
            ReelActionItem(
                icon = Icons.Outlined.ChatBubbleOutline,
                label = reel.metrics.comments.kFormat(),
                onClick = { /* TODO */ }
            )
            
            ReelActionItem(
                icon = Icons.Outlined.Share,
                label = reel.metrics.shares.kFormat(),
                onClick = { /* TODO */ }
            )
            
            ReelActionItem(
                icon = Icons.Default.MoreVert,
                label = "",
                onClick = { /* TODO */ }
            )
        }
        
        // Bottom Info Row
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .navigationBarsPadding()
                .padding(bottom = 24.dp, start = 16.dp, end = 80.dp)
        ) {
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

private fun generateMockReels(): List<Post> {
    return List(5) { i ->
        Post(
            id = "reel_$i",
            authorId = "creator_$i",
            contentType = com.c2c.model.ContentType.ShortVideo,
            mediaUrls = listOf("https://picsum.photos/seed/reel_$i/1080/1920"),
            caption = "Amazing reel content #$i #vibe #c2c",
            category = com.c2c.model.ContentCategory.Entertainment,
            tags = listOf("reel", "vibe"),
            metrics = PostMetrics(views = 50000, likes = 12000, shares = 1500, comments = 800)
        )
    }
}

private fun Long.kFormat(): String = when {
    this >= 1_000_000 -> "%.1fM".format(this / 1_000_000.0)
    this >= 1_000 -> "%.1fK".format(this / 1_000.0).replace(".0K", "k")
    else -> this.toString()
}

private fun Int.kFormat(): String = this.toLong().kFormat()
