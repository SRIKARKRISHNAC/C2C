package com.c2c.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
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
import kotlinx.coroutines.launch

@Composable
fun ChatListScreen(
    onChatClick: (String) -> Unit,
    onProfileClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onGemsClick: () -> Unit
) {
    val allUsers = remember { 
        listOf(
            "Riyaaturplace", "Rahul.pvt_2006", "sarahcodes", "alex_creator", 
            "dev_dan", "mike_kmp", "lisa_ui", "tom_tech",
            "user_9", "user_10", "user_11", "user_12",
            "user_13", "user_14", "user_15", "user_16",
            "user_17", "user_18", "user_19", "user_20",
            "user_21", "user_22", "user_23", "user_24",
            "user_25", "user_26", "user_27", "user_28",
            "user_29", "user_30", "user_31", "user_32"
        ) 
    }
    val itemsPerPage = 8
    val pageCount = (allUsers.size + itemsPerPage - 1) / itemsPerPage
    val pagerState = rememberPagerState(pageCount = { pageCount })
    var showNewChatDialog by remember { mutableStateOf(false) }
    
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            C2CTopAppBar(
                onProfileClick = { onProfileClick("me") },
                onNotificationsClick = onNotificationsClick,
                onGemsClick = onGemsClick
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
                    .background(Color(0xFF333333))
                    .padding(top = 24.dp, bottom = 16.dp, start = 24.dp, end = 24.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.weight(1f)
                    ) { page ->
                        val startIndex = page * itemsPerPage
                        val pageUsers = allUsers.subList(startIndex, minOf(startIndex + itemsPerPage, allUsers.size))
                        
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(32.dp),
                            verticalArrangement = Arrangement.spacedBy(32.dp),
                            userScrollEnabled = false
                        ) {
                            items(pageUsers) { userId ->
                                ChatUserItem(
                                    userId = userId, 
                                    onClick = { onChatClick(userId) }
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(pageCount) { index ->
                            val isSelected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .size(if (isSelected) 10.dp else 8.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) Color(0xFFCE93D8) else Color.Gray)
                            )
                        }
                    }
                }
            }
        }
        
        // New Chat FAB
        FloatingActionButton(
            onClick = { showNewChatDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 32.dp, end = 24.dp),
            containerColor = Color(0xFF9575CD),
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Default.AddComment, contentDescription = "New Chat")
        }
    }
    
    if (showNewChatDialog) {
        AlertDialog(
            onDismissRequest = { showNewChatDialog = false },
            containerColor = Color(0xFF1A1A1A),
            title = { Text("New Message", color = Color.White) },
            text = {
                Column {
                    ListItem(
                        headlineContent = { Text("New Individual Chat", color = Color.White) },
                        leadingContent = { Icon(Icons.Default.Person, contentDescription = null, tint = Color(0xFFCE93D8)) },
                        modifier = Modifier.clickable { showNewChatDialog = false; /* TODO */ },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                    ListItem(
                        headlineContent = { Text("New Group", color = Color.White) },
                        leadingContent = { Icon(Icons.Default.Group, contentDescription = null, tint = Color(0xFFCE93D8)) },
                        modifier = Modifier.clickable { showNewChatDialog = false; /* TODO */ },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )
                }
            },
            confirmButton = {}
        )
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
        Text(
            text = userId, 
            color = Color.White, 
            fontSize = 14.sp
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    userId: String,
    onBackClick: () -> Unit,
    onProfileClick: (String) -> Unit,
    playAudio: (String) -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    val messages = remember { mutableStateListOf<ChatMessage>() }
    val isGroup = userId.contains("Group")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    val audioMap = mapOf(
        "Fah" to "faaah.mp3",
        "Huh" to "HUH.mp3",
        "Sorry" to "sorry.mp3",
        "Meme" to "meme_1.mp3",
        "Haha" to "laughing.mp3",
        "GM" to "good-morning.mp3",
        "GN" to "good-night.mp3"
    )

    Scaffold(
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onProfileClick(userId) }
                    ) {
                        if (isGroup) {
                            Box(modifier = Modifier.size(36.dp)) {
                                C2CAvatar(imageUrl = null, name = "A", modifier = Modifier.size(24.dp).align(Alignment.TopStart))
                                C2CAvatar(imageUrl = null, name = "B", modifier = Modifier.size(24.dp).align(Alignment.BottomEnd).border(1.dp, Color.Black, CircleShape))
                            }
                        } else {
                            C2CAvatar(imageUrl = null, name = userId, modifier = Modifier.size(36.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = if (isGroup) userId else "ft.$userId", color = Color.White, fontSize = 16.sp)
                            if (isGroup) {
                                Text(text = "Riya, Rahul, Alex...", color = Color.Gray, fontSize = 10.sp)
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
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
            Column(modifier = Modifier
                .background(Color.Black)
                .navigationBarsPadding()
                .imePadding()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(audioMap.keys.toList()) { label ->
                        SuggestionChip(
                            onClick = { playAudio(audioMap[label]!!) },
                            label = { Text(label, fontSize = 12.sp) },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = Color(0xFF9575CD).copy(alpha = 0.2f),
                                labelColor = Color(0xFFCE93D8)
                            ),
                            border = null,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
                
                ChatInputBar(
                    text = messageText,
                    onTextChange = { messageText = it },
                    onSend = {
                        if (messageText.isNotBlank()) {
                            messages.add(ChatMessage(text = messageText, isMe = true))
                            val lowerText = messageText.lowercase()
                            audioMap.forEach { (label, audioFile) ->
                                if (lowerText.contains(label.lowercase())) {
                                    playAudio(audioFile)
                                }
                            }
                            messageText = ""
                        }
                    },
                    onCameraClick = {
                        scope.launch { snackbarHostState.showSnackbar("Camera opened for $userId") }
                    },
                    onGifClick = {
                        scope.launch { snackbarHostState.showSnackbar("GIF selector opened") }
                    },
                    onAddClick = {
                        scope.launch { snackbarHostState.showSnackbar("Attachment menu opened") }
                    }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages) { message ->
                MessageBubble(message)
            }
        }
    }
}

@Composable
fun MessageBubble(message: ChatMessage) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (message.isMe) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Surface(
            color = if (message.isMe) Color(0xFF9575CD) else Color(0xFF2A2A2A),
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (message.isMe) 16.dp else 0.dp,
                bottomEnd = if (message.isMe) 0.dp else 16.dp
            )
        ) {
            Text(
                text = message.text,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun ChatInputBar(
    text: String,
    onTextChange: (String) -> Unit,
    onSend: () -> Unit,
    onCameraClick: () -> Unit = {},
    onGifClick: () -> Unit = {},
    onAddClick: () -> Unit = {}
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
            IconButton(onClick = onCameraClick) {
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
            
            IconButton(onClick = if (text.isNotBlank()) onSend else onAddClick) {
                Icon(
                    imageVector = if (text.isNotBlank()) Icons.AutoMirrored.Filled.Send else Icons.Default.Add,
                    contentDescription = if (text.isNotBlank()) "Send" else "Add",
                    tint = if (text.isNotBlank()) Color(0xFF9575CD) else Color.Gray
                )
            }
            
            if (text.isBlank()) {
                IconButton(onClick = onGifClick) {
                    Icon(Icons.Default.Gif, contentDescription = "GIF", tint = Color.Gray)
                }
            }
        }
    }
}

data class ChatMessage(
    val text: String,
    val isMe: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)
