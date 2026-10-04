package com.c2c.ui.screen

import androidx.compose.foundation.BorderStroke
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
import com.c2c.ui.component.ShareBottomSheet
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: User,
    isOwnProfile: Boolean,
    onBackClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onFollowClick: () -> Unit,
    onPostClick: (Post) -> Unit,

    onUserClick: (String) -> Unit = {},
    onGemsClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {}
) {
    val posts = remember { generateUserPosts(user.id) }
    var showGrid by remember { mutableStateOf(true) }
    var isFollowing by remember { mutableStateOf(false) }
    var showGiftDialog by remember { mutableStateOf(false) }
    var showShareSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    Scaffold(
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            C2CTopAppBar(
                title = if (isOwnProfile) "My Profile" else "@${user.username}",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null,
                onGemsClick = onGemsClick,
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
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
        ) {
            item {
                ProfileHeader(
                    user = user, 
                    isOwnProfile = isOwnProfile, 
                    isFollowing = isFollowing,
                    onEditProfileClick = onEditProfileClick, 
                    onFollowClick = { 
                        isFollowing = !isFollowing
                        onFollowClick()
                    },
                    onGiftClick = { showGiftDialog = true }
                )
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
                    Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                        PostCard(
                            post = post, 
                            onClick = { onPostClick(post) },
                            onUserClick = { onUserClick(post.authorId) },
                            onShareClick = {
                                showShareSheet = true
                            },
                            onSaveClick = { saved ->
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

    if (showGiftDialog) {
        GiftGemsDialog(
            username = user.username,
            onDismiss = { showGiftDialog = false },
            onGiftSent = { amount ->
                showGiftDialog = false
                // TODO: Update local balance mock
            }
        )
    }
}

@Composable
fun ProfileHeader(
    user: User,
    isOwnProfile: Boolean,
    isFollowing: Boolean,
    onEditProfileClick: () -> Unit,
    onFollowClick: () -> Unit,
    onGiftClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxWidth().height(260.dp)) {
        // Cover Image
        AsyncImage(
            model = user.coverUrl ?: "https://picsum.photos/seed/profile/1200/400",
            contentDescription = null,
            modifier = Modifier.fillMaxWidth().height(180.dp),
            contentScale = ContentScale.Crop
        )
        
        // Dark overlay on cover
        Box(modifier = Modifier.fillMaxWidth().height(180.dp).background(Color.Black.copy(alpha = 0.2f)))
        
        // Avatar and Info
        Column(
            modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            C2CAvatar(
                imageUrl = user.avatarUrl,
                name = user.displayName,
                modifier = Modifier.size(100.dp).border(4.dp, Color.Black, CircleShape),
                showBorder = false
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = user.displayName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "@${user.username}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                if (user.isVerified) {
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(Icons.Default.CheckCircle, contentDescription = "Verified", tint = Color(0xFF00C853), modifier = Modifier.size(16.dp))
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
                color = Color.White,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        if (isOwnProfile) {
            C2CButton(text = "Edit Profile", variant = ButtonVariant.Outlined, onClick = onEditProfileClick, modifier = Modifier.width(200.dp))
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                C2CButton(
                    text = if (isFollowing) "Following" else "Follow", 
                    variant = if (isFollowing) ButtonVariant.Outlined else ButtonVariant.Primary,
                    onClick = onFollowClick, 
                    modifier = Modifier.weight(1f)
                )
                C2CButton(
                    text = "Gift 💎",
                    variant = ButtonVariant.Secondary,
                    onClick = onGiftClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun GiftGemsDialog(
    username: String,
    onDismiss: () -> Unit,
    onGiftSent: (Int) -> Unit
) {
    var amount by remember { mutableStateOf("50") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1A1A),
        title = { Text("Gift Gems to @$username", color = Color.White) },
        text = {
            Column {
                Text("Select or enter amount", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(10, 50, 100, 500).forEach { valAmt ->
                        val isSelected = amount == valAmt.toString()
                        Surface(
                            modifier = Modifier.weight(1f).clickable { amount = valAmt.toString() },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) Color(0xFF9575CD) else Color(0xFF2A2A2A),
                            border = if (isSelected) null else BorderStroke(1.dp, Color.Gray)
                        ) {
                            Text(
                                text = valAmt.toString(),
                                color = Color.White,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                TextField(
                    value = amount,
                    onValueChange = { if (it.all { char -> char.isDigit() }) amount = it },
                    placeholder = { Text("Custom amount", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF2A2A2A),
                        unfocusedContainerColor = Color(0xFF2A2A2A),
                        focusedIndicatorColor = Color(0xFF9575CD)
                    )
                )
            }
        },
        confirmButton = {
            C2CButton(
                text = "Send 💎",
                onClick = { onGiftSent(amount.toIntOrNull() ?: 0) },
                enabled = (amount.toIntOrNull() ?: 0) > 0
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}

@Composable
fun ProfileStatsSection(user: User) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Reputation Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Reputation Score", style = MaterialTheme.typography.labelMedium, color = Color(0xFF00C853))
                    Text(text = user.reputationScore.currentScore.kFormat(), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black, color = Color.White)
                }
                C2CRankBadge(user.reputationScore.rank)
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Rank Progress
            Column {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = "Rank Progress", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(text = "${(user.reputationScore.rankProgress * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = { user.reputationScore.rankProgress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                    color = Color(0xFF00C853),
                    trackColor = Color(0xFF2A2A2A)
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
        Text(text = value, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
        Text(text = label, fontSize = 10.sp, color = Color.Gray)
    }
}

@Composable
fun ProfileTabs(showGrid: Boolean, onTabChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 16.dp),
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
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        val rows = posts.chunked(3)
        rows.forEach { rowPosts ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowPosts.forEach { post ->
                    Box(modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(12.dp)).clickable { onPostClick(post) }) {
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
    this >= 1_000 -> "%.1fK".format(this / 1_000.0).replace(".0K", "k")
    else -> this.toString()
}

private fun Int.kFormat(): String = this.toLong().kFormat()
