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
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.c2c.ui.viewmodel.ChatViewModel
import kotlinx.coroutines.launch

@Composable
fun ChatListScreen(
    modifier: Modifier = Modifier,
    onChatClick: (String) -> Unit,
    onProfileClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onGemsClick: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showNewChatDialog by remember { mutableStateOf(false) }
    var targetUsername by remember { mutableStateOf("") }
    val activeConversations = remember { mutableStateListOf<String>() }
    
    Box(modifier = modifier.fillMaxSize()) {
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
                hint = "Search users or messages...",
                onSearchClick = { /* TODO */ }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (activeConversations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(text = "No active conversations yet", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Tap + to message a real user!", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(activeConversations) { userId ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1A1A1A))
                                .clickable { onChatClick(userId) }
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            C2CAvatar(imageUrl = null, name = userId, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = userId, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(text = "Tap to open chat", color = Color.Gray, fontSize = 12.sp)
                            }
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
            title = { Text("Start Chat with Real User", color = Color.White) },
            text = {
                Column {
                    Text("Enter Username or User ID", color = Color.Gray, fontSize = 12.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = targetUsername,
                        onValueChange = { targetUsername = it },
                        placeholder = { Text("e.g. srikarkrishna", color = Color.Gray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            cursorColor = Color(0xFF00C853),
                            focusedBorderColor = Color(0xFF00C853)
                        )
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (targetUsername.isNotBlank()) {
                            val target = targetUsername.trim()
                            if (!activeConversations.contains(target)) {
                                activeConversations.add(target)
                            }
                            showNewChatDialog = false
                            onChatClick(target)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
                ) {
                    Text("Start Chat", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewChatDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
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
    viewModel: ChatViewModel? = null,
    onBackClick: () -> Unit,
    onProfileClick: (String) -> Unit,
    playAudio: (String) -> Unit
) {
    var messageText by remember { mutableStateOf("") }
    val liveMessagesState = viewModel?.getMessagesForUser(userId)?.collectAsState()
    val messages = remember(liveMessagesState?.value) { liveMessagesState?.value ?: listOf() }

    val listState = rememberLazyListState()
    val isGroup = userId.contains("Group")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Auto-scroll to bottom whenever a new message is received or sent
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }
    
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
                            Box {
                                C2CAvatar(imageUrl = null, name = userId, modifier = Modifier.size(36.dp))
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF00C853))
                                        .align(Alignment.BottomEnd)
                                        .border(1.dp, Color.Black, CircleShape)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = if (isGroup) userId else "ft.$userId", color = Color.White, fontSize = 16.sp)
                            if (isGroup) {
                                Text(text = "Group conversation", color = Color.Gray, fontSize = 10.sp)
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
                            val textToSend = messageText
                            viewModel?.sendMessage(userId, textToSend)
                            val lowerText = textToSend.lowercase()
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
            state = listState,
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
