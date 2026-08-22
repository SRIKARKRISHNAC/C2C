package com.c2c.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c2c.model.Post
import com.c2c.ui.component.C2CAvatar
import com.c2c.ui.component.C2CTopAppBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(onBackClick: () -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Search",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Search Screen - Coming Soon", color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(onBackClick: () -> Unit) {
    var caption by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("Travel") }
    var tags by remember { mutableStateOf("") }
    val categories = listOf("Travel", "Technology", "Food", "Entertainment", "Lifestyle")
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            C2CTopAppBar(
                title = "Create Post",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Media Placeholder
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF1A1A1A)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Select Photo or Video", color = Color.Gray)
                }
            }

            // Caption
            TextField(
                value = caption,
                onValueChange = { caption = it },
                placeholder = { Text("Write a caption...", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF1A1A1A),
                    unfocusedContainerColor = Color(0xFF1A1A1A),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                minLines = 3
            )

            // Category Selection
            Column {
                Text("Select Category", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF9575CD),
                                selectedLabelColor = Color.White,
                                containerColor = Color(0xFF1A1A1A),
                                labelColor = Color.Gray
                            ),
                            border = null
                        )
                    }
                }
            }

            // Tags
            TextField(
                value = tags,
                onValueChange = { tags = it },
                placeholder = { Text("Add tags (e.g. #nature #vibe)", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF1A1A1A),
                    unfocusedContainerColor = Color(0xFF1A1A1A),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp),
                leadingIcon = { Icon(Icons.Default.Tag, contentDescription = null, tint = Color.Gray) }
            )

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = {
                    scope.launch {
                        snackbarHostState.showSnackbar("Post published successfully!")
                        delay(1000)
                        onBackClick()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9575CD)),
                shape = RoundedCornerShape(28.dp),
                enabled = caption.isNotBlank()
            ) {
                Text("Post Now", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(post: Post, onBackClick: () -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Post Detail",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Post Detail for ${post.id} - Coming Soon", color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(onBackClick: () -> Unit, onLogout: () -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Settings",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black).padding(16.dp)) {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Logout", color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(onBackClick: () -> Unit) {
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Edit Profile",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black), contentAlignment = Alignment.Center) {
            Text("Edit Profile Screen - Coming Soon", color = Color.White)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(onBackClick: () -> Unit) {
    val notifications = remember { generateMockNotifications() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    Scaffold(
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            C2CTopAppBar(
                title = "Notifications",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black)) {
            // Demo Button
            Button(
                onClick = {
                    scope.launch {
                        triggerLocalNotification("System", "You have a new follower!") { message ->
                            scope.launch {
                                snackbarHostState.showSnackbar(message)
                            }
                        }
                    }
                },
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9575CD))
            ) {
                Text("Demo Pop-up Notification")
            }
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(notifications) { notification ->
                    NotificationItem(notification)
                }
            }
        }
    }
}

@Composable
fun NotificationItem(notification: NotificationData) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1A1A1A))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        C2CAvatar(imageUrl = null, name = notification.user, modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = buildString {
                    append(notification.user)
                    append(" ")
                    append(notification.action)
                },
                color = Color.White,
                fontSize = 14.sp
            )
            Text(text = "2 hours ago", color = Color.Gray, fontSize = 12.sp)
        }
        Icon(
            imageVector = notification.icon,
            contentDescription = null,
            tint = notification.iconTint,
            modifier = Modifier.size(20.dp)
        )
    }
}

data class NotificationData(
    val user: String,
    val action: String,
    val icon: ImageVector,
    val iconTint: Color
)

private fun generateMockNotifications() = listOf(
    NotificationData("Riya", "liked your post", Icons.Default.Favorite, Color.Red),
    NotificationData("Rahul", "watered your garden", Icons.Default.Park, Color(0xFF00C853)),
    NotificationData("Sarah", "sent you a message", Icons.Default.ChatBubble, Color(0xFFCE93D8)),
    NotificationData("Alex", "started following you", Icons.Default.PersonAdd, Color.Cyan),
    NotificationData("Dani", "boosted your Bloom", Icons.Default.ElectricBolt, Color.Yellow)
)

/**
 * Mock function to trigger a local "Pop-up" notification
 */
fun triggerLocalNotification(title: String, message: String, onShow: (String) -> Unit) {
    // In a real app, this would use NotificationManager
    onShow("$title: $message")
}
