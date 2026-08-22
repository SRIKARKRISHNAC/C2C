package com.c2c.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c2c.ui.component.C2CAvatar
import com.c2c.ui.component.C2CSearchBar
import com.c2c.ui.component.C2CTopAppBar

@Composable
fun ChatListScreen(
    onChatClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    onNotificationsClick: () -> Unit
) {
    val users = remember { List(8) { "user_${it + 1}" } }
    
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
            onSearchClick = { /* TODO */ }
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Main container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF555555)) // Grey container from screenshot
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    items(users) { userId ->
                        ChatUserItem(userId = userId, onClick = { onChatClick(userId) })
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // Page indicator
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(4) { index ->
                        Box(
                            modifier = Modifier
                                .size(if (index == 0) 10.dp else 8.dp)
                                .clip(CircleShape)
                                .background(if (index == 0) Color(0xFFCE93D8) else Color.LightGray)
                        )
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(100.dp)) // Padding for bottom nav
    }
}

@Composable
fun ChatUserItem(userId: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box {
            C2CAvatar(
                imageUrl = null,
                name = userId,
                modifier = Modifier.size(80.dp)
            )
            // Purple badge
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.TopEnd)
                    .clip(CircleShape)
                    .background(Color(0xFF9575CD)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "+4", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = userId, color = Color.LightGray, fontSize = 14.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    userId: String,
    onBackClick: () -> Unit,
    playAudio: (String) -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    
    val keywords = mapOf(
        "fah" to "faaah.mp3",
        "huh" to "HUH.mp3",
        "sorry" to "sorry.mp3",
        "meme" to "meme_1.mp3",
        "haha" to "laughing.mp3",
        "lol" to "laughing.mp3",
        "gm" to "good-morning.mp3",
        "gn" to "good-night.mp3"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        C2CAvatar(imageUrl = null, name = userId, modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "ft.$userId", color = Color.White, fontSize = 16.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO */ }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        bottomBar = {
            ChatInputBar(
                text = messageText,
                onTextChange = { messageText = it },
                onSend = {
                    if (messageText.isNotBlank()) {
                        messages.add(ChatMessage(text = messageText, isMe = true))
                        
                        // Check for keywords
                        val words = messageText.lowercase().split(" ", ".", "!", "?")
                        words.forEach { word ->
                            keywords[word]?.let { audioFile ->
                                playAudio(it)
                            }
                        }
                        
                        messageText = ""
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
        ) {
            // Message list would go here
        }
    }
}

@Composable
fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        color = Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1A1A1A))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { /* Camera */ }) {
                Icon(Icons.Default.PhotoCamera, contentDescription = "Camera", tint = Color.Gray)
            }
            
            TextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = { Text("Message here.....", color = Color.Gray, fontSize = 14.sp) },
                modifier = Modifier.weight(1f),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = Color.White,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                )
            )
            
            IconButton(onClick = onSend) {
                Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.Gray)
            }
            
            IconButton(onClick = { /* GIF */ }) {
                Icon(Icons.Default.Gif, contentDescription = "GIF", tint = Color.Gray)
            }
        }
    }
}

data class ChatMessage(
    val text: String,
    val isMe: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
