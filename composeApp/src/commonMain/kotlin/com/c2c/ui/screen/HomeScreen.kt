package com.c2c.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.c2c.model.*
import com.c2c.ui.component.*
import com.c2c.ui.theme.C2CSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onCreatePostClick: () -> Unit,
    onPostClick: (Post) -> Unit
) {
    val posts = remember { generateMockPosts() }
    
    Scaffold(
        topBar = {
            C2CTopAppBar(
                title = "C2C",
                actions = {
                    C2CIconButton(icon = Icons.Default.Notifications, onClick = { /* TODO */ })
                    IconButton(onClick = onProfileClick) {
                        C2CAvatar(
                            imageUrl = "https://api.dicebear.com/7.x/avataaars/svg?seed=alex",
                            name = "Alex Chen",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onCreatePostClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Post")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            C2CSearchBar(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                onSearchClick = onSearchClick
            )
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(posts) { post ->
                    PostCard(post = post, onClick = { onPostClick(post) })
                }
            }
        }
    }
}

@Composable
fun PostCard(
    post: Post,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isLiked by remember { mutableStateOf(false) }
    var isSaved by remember { mutableStateOf(false) }
    val likesCount = if (isLiked) post.metrics.likes + 1 else post.metrics.likes
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                C2CAvatar(
                    imageUrl = null, // In real app, from user repo
                    name = "Creator ${post.authorId}",
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Alex Chen", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "2h ago", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(4.dp))
                        C2CRankBadge(CreatorRank.Gold)
                    }
                }
                C2CIconButton(icon = Icons.Default.MoreVert, onClick = { /* TODO */ })
            }
            
            // Content
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = post.mediaUrls.firstOrNull(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                
                if (post.contentType == ContentType.ShortVideo) {
                    Icon(
                        Icons.Default.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White.copy(alpha = 0.8f),
                        modifier = Modifier.size(48.dp).align(Alignment.Center)
                    )
                }
            }
            
            // Actions
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    C2CIconButton(
                        icon = if (isLiked) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                        tint = if (isLiked) Color.Red else MaterialTheme.colorScheme.onSurface,
                        onClick = { isLiked = !isLiked }
                    )
                    Text(text = likesCount.kFormat(), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    C2CIconButton(icon = Icons.Default.ChatBubbleOutline, onClick = { /* TODO */ })
                    Text(text = post.metrics.comments.kFormat(), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    C2CIconButton(icon = Icons.Outlined.Share, onClick = { /* TODO */ })
                }
                
                C2CIconButton(
                    icon = if (isSaved) Icons.Default.Bookmark else Icons.Outlined.BookmarkBorder,
                    tint = if (isSaved) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                    onClick = { isSaved = !isSaved }
                )
            }
            
            // Caption
            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)) {
                Text(
                    text = post.caption,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    post.tags.take(3).forEach { tag ->
                        Text(text = "#$tag", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

private fun generateMockPosts(): List<Post> {
    return listOf(
        Post(
            id = "post_1",
            authorId = "demo_user_1",
            contentType = ContentType.ShortVideo,
            mediaUrls = listOf("https://picsum.photos/seed/video1/720/1280"),
            caption = "Building C2C with Kotlin Multiplatform! 🚀 #kotlin #kmp #android",
            category = ContentCategory.Technology,
            tags = listOf("kotlin", "kmp", "android"),
            metrics = PostMetrics(views = 125_000, likes = 8400, saves = 3200, shares = 1100, comments = 340)
        ),
        Post(
            id = "post_2",
            authorId = "demo_user_2",
            contentType = ContentType.Image,
            mediaUrls = listOf("https://picsum.photos/seed/code2/720/1280"),
            caption = "Late night design iterations. The Bloom Garden is looking good! 🌱",
            category = ContentCategory.Art,
            tags = listOf("design", "uiux", "mobile"),
            metrics = PostMetrics(views = 45_000, likes = 3200, saves = 1800, shares = 450, comments = 180)
        )
    )
}

private fun Long.kFormat(): String = when {
    this >= 1_000_000 -> "%.1fM".format(this / 1_000_000.0)
    this >= 1_000 -> "%.1fK".format(this / 1_000.0)
    else -> this.toString()
}

private fun Int.kFormat(): String = this.toLong().kFormat()
