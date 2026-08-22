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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onProfileClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onGemsClick: () -> Unit,
    onPostClick: (Post) -> Unit
) {
    val posts = remember { generateMockPosts() }
    val pulses = remember { generateMockPulses() }
    var selectedPulse by remember { mutableStateOf<Pulse?>(null) }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        C2CTopAppBar(
            onProfileClick = { onProfileClick("me") }, // Use a mock "me" ID or actual user ID if available
            onNotificationsClick = onNotificationsClick,
            onGemsClick = onGemsClick
        )
        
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
        
        C2CSearchBar(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            onSearchClick = onSearchClick
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items(posts) { post ->
                PostCard(
                    post = post, 
                    onClick = { onPostClick(post) },
                    onUserClick = { onProfileClick(post.authorId) }
                )
            }
        }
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
    onUserClick: () -> Unit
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
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // User Header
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
                    Text(
                        text = "ft.${post.authorId}",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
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
                
                // Image with Double-Tap
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { onClick() },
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
                    AsyncImage(
                        model = post.mediaUrls.firstOrNull(),
                        contentDescription = null,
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
                    modifier = Modifier.padding(horizontal = 4.dp)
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
                onClick = { isLiked = !isLiked },
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF2A2A2A))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(text = "Comment....", color = Color.Gray, fontSize = 12.sp)
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            C2CIconButton(
                icon = Icons.Outlined.Share,
                onClick = { /* TODO */ },
                modifier = Modifier.size(24.dp)
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            C2CIconButton(
                icon = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                tint = Color.White,
                onClick = { isSaved = !isSaved },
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

private fun generateMockPulses() = listOf(
    Pulse("1", "Riya", null, "https://picsum.photos/seed/pulse1/1080/1920", "Living my best life in the mountains! 🏔️"),
    Pulse("2", "Rahul", null, "https://picsum.photos/seed/pulse2/1080/1920", "New gym progress check. Feeling strong! 💪"),
    Pulse("3", "Sarah", null, "https://picsum.photos/seed/pulse3/1080/1920", "Just finished my first KMP app! 💻"),
    Pulse("4", "Alex", null, "https://picsum.photos/seed/pulse4/1080/1920", "Check out this sunset view... 🌅"),
    Pulse("5", "Dani", null, "https://picsum.photos/seed/pulse5/1080/1920", "Cooking something special tonight! 🍳")
)

private fun generateMockPosts(): List<Post> {
    return listOf(
        Post(
            id = "post_1",
            authorId = "Riyaaturplace",
            contentType = ContentType.Image,
            mediaUrls = listOf("https://picsum.photos/seed/kashmir/800/800"),
            caption = "What a beautiful place to be at.\nThis is kashmir a wonder full place to makeup at.",
            category = ContentCategory.Travel,
            tags = listOf("kashmir", "beauty"),
            metrics = PostMetrics(views = 25000, likes = 6400, saves = 1200, shares = 800, comments = 400)
        ),
        Post(
            id = "post_2",
            authorId = "Rahul.pvt_2006",
            contentType = ContentType.Image,
            mediaUrls = listOf("https://picsum.photos/seed/monkey/800/800"),
            caption = "So tru that I had to actually try it....\n😂😂😂",
            category = ContentCategory.Entertainment,
            tags = listOf("funny", "relatable"),
            metrics = PostMetrics(views = 15000, likes = 3200, saves = 600, shares = 300, comments = 150)
        )
    )
}

private fun Long.kFormat(): String = when {
    this >= 1_000_000 -> "%.1fM".format(this / 1_000_000.0)
    this >= 1_000 -> "%.1fK".format(this / 1_000.0).replace(".0K", "k")
    else -> this.toString()
}

private fun Int.kFormat(): String = this.toLong().kFormat()
