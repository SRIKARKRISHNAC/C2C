package com.c2c.ui.screen

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.c2c.model.*
import com.c2c.ui.component.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: User,
    isOwnProfile: Boolean,
    onBackClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onFollowClick: () -> Unit,
    onPostClick: (Post) -> Unit,
    onSettingsClick: () -> Unit = {}
) {
    val posts = remember { generateUserPosts(user.id) }
    var showGrid by remember { mutableStateOf(true) }
    
    Scaffold(
        topBar = {
            C2CTopAppBar(
                title = if (isOwnProfile) "My Profile" else "@${user.username}",
                showBackButton = true,
                onBackClick = onBackClick,
                actions = {
                    if (isOwnProfile) {
                        C2CIconButton(icon = Icons.Outlined.Settings, onClick = onSettingsClick)
                    } else {
                        C2CIconButton(icon = Icons.Default.MoreVert, onClick = { /* TODO */ })
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            item {
                ProfileHeader(user, isOwnProfile, onEditProfileClick, onFollowClick)
            }
            
            item {
                ProfileStatsSection(user)
            }
            
            item {
                ProfileTabs(showGrid = showGrid, onTabChange = { showGrid = it })
            }
            
            if (showGrid) {
                item {
                    PostGridSection(posts, onPostClick)
                }
            } else {
                items(posts) { post ->
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        PostCard(post = post, onClick = { onPostClick(post) })
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileHeader(
    user: User,
    isOwnProfile: Boolean,
    onEditProfileClick: () -> Unit,
    onFollowClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
        // Cover Image
        AsyncImage(
            model = user.coverUrl ?: "https://picsum.photos/seed/profile/1200/400",
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(180.dp),
            contentScale = ContentScale.Crop
        )
        
        // Dark overlay on cover for text readability if needed
        Box(modifier = Modifier.fillMaxWidth().height(180.dp).background(Color.Black.copy(alpha = 0.2f)))
        
        // Avatar and Info
        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            C2CAvatar(
                imageUrl = user.avatarUrl,
                name = user.displayName,
                modifier = Modifier.size(100.dp).border(4.dp, MaterialTheme.colorScheme.surface, CircleShape),
                showBorder = false
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = user.displayName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "@${user.username}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (user.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
    
    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (user.bio.isNotBlank()) {
            Text(
                text = user.bio,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (isOwnProfile) {
            C2CButton(text = "Edit Profile", variant = ButtonVariant.Outlined, onClick = onEditProfileClick, modifier = Modifier.width(200.dp))
        } else {
            C2CButton(text = "Follow", onClick = onFollowClick, modifier = Modifier.width(200.dp))
        }
    }
}

@Composable
fun ProfileStatsSection(user: User) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Reputation Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Reputation Score", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text(text = user.reputationScore.currentScore.kFormat(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                }
                C2CRankBadge(user.reputationScore.rank)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Rank Progress
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Rank Progress", style = MaterialTheme.typography.labelSmall)
                    Text(text = "${(user.reputationScore.rankProgress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { user.reputationScore.rankProgress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Social Stats
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                StatItem(label = "Followers", value = user.followerCount.kFormat())
                StatItem(label = "Following", value = user.followingCount.kFormat())
                StatItem(label = "Posts", value = user.postCount.kFormat())
                StatItem(label = "Total Views", value = user.totalViews.kFormat())
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(text = label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ProfileTabs(showGrid: Boolean, onTabChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TabButton(selected = showGrid, icon = Icons.Default.GridView, label = "Grid", onClick = { onTabChange(true) }, modifier = Modifier.weight(1f))
        TabButton(selected = !showGrid, icon = Icons.Default.ViewStream, label = "List", onClick = { onTabChange(false) }, modifier = Modifier.weight(1f))
    }
}

@Composable
fun TabButton(selected: Boolean, icon: ImageVector, label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    C2CButton(
        text = label,
        variant = if (selected) ButtonVariant.Secondary else ButtonVariant.Text,
        onClick = onClick,
        modifier = modifier
    )
}

@Composable
fun PostGridSection(posts: List<Post>, onPostClick: (Post) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        val rows = posts.chunked(3)
        rows.forEach { rowPosts ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowPosts.forEach { post ->
                    Box(modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(8.dp)).clickable { onPostClick(post) }) {
                        AsyncImage(
                            model = post.mediaUrls.firstOrNull(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
                repeat(3 - rowPosts.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

private fun generateUserPosts(userId: String): List<Post> {
    return List(12) { i ->
        Post(
            id = "post_$i",
            authorId = userId,
            contentType = if (i % 3 == 0) ContentType.ShortVideo else ContentType.Image,
            mediaUrls = listOf("https://picsum.photos/seed/profile_$i/400/400"),
            caption = "Post #$i by $userId",
            category = ContentCategory.entries[i % ContentCategory.entries.size],
            tags = listOf("creator", "vibe"),
            metrics = PostMetrics(views = 1200L * (i + 1), likes = 100 * (i + 1), saves = 20 * (i + 1))
        )
    }
}

private fun Long.kFormat(): String = when {
    this >= 1_000_000 -> "%.1fM".format(this / 1_000_000.0)
    this >= 1_000 -> "%.1fK".format(this / 1_000.0)
    else -> this.toString()
}

private fun Int.kFormat(): String = this.toLong().kFormat()
