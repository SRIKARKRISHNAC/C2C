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
import androidx.compose.material.icons.outlined.*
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPostClick: (Post) -> Unit
) {
    val posts = remember { generateMockPosts() }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        C2CTopAppBar(
            onProfileClick = onProfileClick,
            onNotificationsClick = onNotificationsClick
        )
        
        C2CSearchBar(
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            onSearchClick = onSearchClick
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp), // Space for bottom bar
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            items(posts) { post ->
                PostCard(post = post, onClick = { onPostClick(post) })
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
    var commentText by remember { mutableStateOf("") }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
    ) {
        // Card Background
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)) // Dark grey
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // User Header
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                
                // Caption
                Text(
                    text = post.caption,
                    color = Color.White,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onClick() }
                ) {
                    AsyncImage(
                        model = post.mediaUrls.firstOrNull(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Metrics text
                Text(
                    text = "${post.metrics.likes.kFormat()} Likes  ${post.metrics.comments.kFormat()} Comments",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Actions Row (outside/below card as per screenshot)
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
            
            // Comment input box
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
