package com.c2c.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import android.net.Uri
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.border
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.PlayArrow
import com.c2c.util.parseMediaModel
import com.c2c.model.ChatMessage
import com.c2c.model.ConversationSummary
import com.c2c.ui.component.C2CAvatar
import com.c2c.ui.component.C2CTopAppBar
import com.c2c.ui.viewmodel.ChatViewModel
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ChatPurple = Color(0xFF9575CD)
private val ChatSurface = Color(0xFF1A1A1A)
private val ChatSounds = mapOf(
    "Fah" to "faaah.mp3",
    "Huh" to "HUH.mp3",
    "Sorry" to "sorry.mp3",
    "Meme" to "meme_1.mp3",
    "Haha" to "laughing.mp3",
    "GM" to "good-morning.mp3",
    "GN" to "good-night.mp3"
)

@Composable
private fun ChatLifecycle(viewModel: ChatViewModel, accountId: String?, peerId: String? = null) {
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner, viewModel, accountId, peerId) {
        fun resume() {
            if (peerId != null) viewModel.setConversationVisible(peerId, true)
            viewModel.refresh()
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> resume()
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP ->
                    if (peerId != null) viewModel.setConversationVisible(peerId, false)
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        if (owner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) resume()
        onDispose {
            owner.lifecycle.removeObserver(observer)
            if (peerId != null) viewModel.setConversationVisible(peerId, false)
        }
    }
}

@Composable
fun ChatListScreen(
    viewModel: ChatViewModel,
    onSignInClick: () -> Unit,
    modifier: Modifier = Modifier,
    onChatClick: (String) -> Unit,
    onProfileClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onGemsClick: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var searchQuery by rememberSaveable(state.userId) { mutableStateOf("") }
    ChatLifecycle(viewModel, state.userId)
    val query = searchQuery.trim()
    val people = state.conversations.filter {
        it.participant.name.contains(query, ignoreCase = true) ||
            it.participant.username.contains(query, ignoreCase = true)
    }

    Column(modifier.fillMaxSize().background(Color.Black)) {
        C2CTopAppBar(onProfileClick = { onProfileClick("me") },
            onNotificationsClick = onNotificationsClick, onGemsClick = onGemsClick)
        Row(Modifier.padding(horizontal = 24.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TextField(
                value = searchQuery, onValueChange = { searchQuery = it },
                placeholder = { Text("Search people…") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    { IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Close, "Clear search") } }
                } else null,
                modifier = Modifier.weight(1f),
                singleLine = true, shape = RoundedCornerShape(16.dp),
                colors = chatTextFieldColors()
            )
            IconButton(onClick = viewModel::refresh, enabled = !state.isLoadingPeople) {
                Icon(Icons.Default.Refresh, "Refresh people and messages", tint = ChatPurple)
            }
        }
        if (state.signInRequired) {
            ChatStatus("Sign in to chat with real users.", "Sign in", onSignInClick, Modifier.weight(1f))
        } else {
            state.peopleError?.let { ChatError(it, viewModel::refresh) }
            state.messageError?.let { ChatError(it, viewModel::refresh) }
            if (state.isLoadingPeople || state.isLoadingMessages) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = ChatPurple)
            }
            when {
                state.userId == null || (state.isLoadingPeople && state.conversations.isEmpty()) ->
                    ChatStatus("Loading people…", modifier = Modifier.weight(1f))
                state.peopleError != null && state.conversations.isEmpty() -> Spacer(Modifier.weight(1f))
                state.conversations.isEmpty() ->
                    ChatStatus("No other users yet", modifier = Modifier.weight(1f))
                people.isEmpty() -> ChatStatus("No matching people", modifier = Modifier.weight(1f))
                else -> LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(people, key = { it.participant.id }) { conversation ->
                        ConversationRow(conversation, state.userId.orEmpty()) { onChatClick(conversation.participant.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ConversationRow(conversation: ConversationSummary, currentUserId: String, onClick: () -> Unit) {
    val person = conversation.participant
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(ChatSurface).clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        C2CAvatar(imageUrl = person.avatarUrl, name = person.name, modifier = Modifier.size(48.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(person.name, color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
            Text("@${person.username}", color = Color.LightGray, fontSize = 12.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            val last = conversation.latestMessage
            val preview = if (last == null) "Start a conversation"
                else (if (last.senderId == currentUserId) "You: " else "") + last.text
            Text(preview, color = if (conversation.unreadCount > 0) Color.White else Color.Gray,
                fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                fontWeight = if (conversation.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            conversation.latestMessage?.let { Text(chatTimestamp(it.timestamp), fontSize = 11.sp, color = Color.Gray) }
            if (conversation.unreadCount > 0) {
                Badge(containerColor = ChatPurple, modifier = Modifier.semantics {
                    contentDescription = "${conversation.unreadCount} unread messages"
                }) { Text(conversation.unreadCount.toString(), color = Color.White) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    userId: String,
    viewModel: ChatViewModel,
    onSignInClick: () -> Unit,
    onBackClick: () -> Unit,
    playAudio: (String) -> Unit
) {
    val state by viewModel.state.collectAsState()
    ChatLifecycle(viewModel, state.userId, userId)
    val participant = state.conversations.firstOrNull { it.participant.id == userId }?.participant
    val messages = state.messages.filter {
        (it.senderId == state.userId && it.receiverId == userId) ||
            (it.receiverId == state.userId && it.senderId == userId)
    }
    val listState = rememberLazyListState()
    var showSendMediaModal by remember { mutableStateOf(false) }
    var activeViewerMessage by remember { mutableStateOf<ChatMessage?>(null) }

    LaunchedEffect(messages.lastOrNull()?.id) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        C2CAvatar(participant?.avatarUrl, participant?.name ?: "", Modifier.size(40.dp))
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(participant?.name ?: "Conversation", color = Color.White, fontSize = 17.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                            participant?.let { Text("@${it.username}", color = Color.Gray, fontSize = 12.sp) }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, "Refresh conversation", tint = ChatPurple)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Black)
            )
        },
        bottomBar = {
            if (!state.signInRequired) Column(Modifier.navigationBarsPadding().imePadding()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ChatSounds.keys.toList(), key = { it }) { label ->
                        SuggestionChip(
                            onClick = { playAudio(ChatSounds.getValue(label)) },
                            label = { Text(label, fontSize = 12.sp) },
                            modifier = Modifier.semantics { contentDescription = "Play $label sound" },
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = ChatPurple.copy(alpha = 0.2f),
                                labelColor = Color(0xFFCE93D8)
                            ),
                            border = null,
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }
                state.sendError?.let { Text(it, color = Color(0xFFFFB4AB), fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp)) }
                ChatInputBar(
                    text = state.drafts[userId].orEmpty(),
                    onTextChange = { viewModel.updateDraft(userId, it) },
                    onSend = {
                        val text = state.drafts[userId].orEmpty()
                        viewModel.sendMessage(userId)
                        // Restore the original local sound effects; audio is not sent as a message.
                        ChatSounds.forEach { (label, file) ->
                            if (text.contains(label, ignoreCase = true)) playAudio(file)
                        }
                    },
                    onAttachClick = { showSendMediaModal = true },
                    enabled = participant != null && state.userId != null && state.sendingPeer == null,
                    sending = state.sendingPeer == userId
                )
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            Column(Modifier.fillMaxSize()) {
                if (state.signInRequired) {
                    ChatStatus("Sign in to chat with real users.", "Sign in", onSignInClick, Modifier.weight(1f))
                } else {
                    state.peopleError?.let { ChatError(it, viewModel::refresh) }
                    state.messageError?.let { ChatError(it, viewModel::refresh) }
                    state.readError?.let { ChatError(it, viewModel::refresh) }
                    if (state.isLoadingPeople || state.isLoadingMessages) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth(), color = ChatPurple)
                    }
                    when {
                        messages.isEmpty() && (state.isLoadingMessages || state.isLoadingPeople) ->
                            ChatStatus("Loading conversation…", modifier = Modifier.weight(1f))
                        participant == null && !state.isLoadingPeople && state.peopleError == null ->
                            ChatStatus("This person is no longer available.", modifier = Modifier.weight(1f))
                        messages.isEmpty() && state.messageError == null ->
                            ChatStatus("Start a conversation", modifier = Modifier.weight(1f))
                        else -> LazyColumn(
                            state = listState, modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(messages, key = { it.id }) { message ->
                                MessageBubble(
                                    message = message,
                                    isMe = message.senderId == state.userId,
                                    onViewMedia = { msg ->
                                        activeViewerMessage = msg
                                        val maxAllowed = if (msg.viewMode == "view_once") 1 else 2
                                        viewModel.recordMediaViewed(msg.id, msg.viewCount, maxAllowed)
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (showSendMediaModal) {
                SendMediaModal(
                    onDismiss = { showSendMediaModal = false },
                    onSendMedia = { mediaUrl, mediaType, viewMode, caption ->
                        viewModel.sendMediaMessage(
                            peerId = userId,
                            mediaUrl = mediaUrl,
                            mediaType = mediaType,
                            viewMode = viewMode,
                            caption = caption
                        )
                    }
                )
            }

            activeViewerMessage?.let { msg ->
                FullScreenMediaViewer(
                    message = msg,
                    onClose = { activeViewerMessage = null }
                )
            }
        }
    }
}

@Composable
private fun ChatError(message: String, retry: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(message, color = Color(0xFFFFB4AB), fontSize = 12.sp, modifier = Modifier.weight(1f))
        TextButton(onClick = retry) { Text("Retry", color = ChatPurple) }
    }
}

@Composable
private fun ChatStatus(
    message: String, action: String? = null, onAction: () -> Unit = {}, modifier: Modifier = Modifier
) {
    Box(modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(message, color = Color.LightGray)
            if (action != null) TextButton(onClick = onAction) { Text(action, color = ChatPurple) }
        }
    }
}

@Composable
fun MessageBubble(
    message: ChatMessage,
    isMe: Boolean,
    onViewMedia: (ChatMessage) -> Unit = {}
) {
    val maxAllowedViews = when (message.viewMode) {
        "view_once" -> 1
        "view_twice" -> 2
        else -> Int.MAX_VALUE
    }
    val viewsRemaining = (maxAllowedViews - message.viewCount).coerceAtLeast(0)
    val isExpired = message.isExpired || (message.viewMode != "standard" && viewsRemaining <= 0)

    Box(Modifier.fillMaxWidth(), contentAlignment = if (isMe) Alignment.CenterEnd else Alignment.CenterStart) {
        Surface(
            modifier = Modifier.widthIn(max = 300.dp),
            color = if (isMe) ChatPurple else Color(0xFF2A2A2A),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                if (!message.mediaUrl.isNullOrBlank()) {
                    if (message.viewMode == "standard") {
                        // Permanent media
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.3f))
                                .clickable { onViewMedia(message) }
                        ) {
                            AsyncImage(
                                model = parseMediaModel(message.mediaUrl),
                                contentDescription = "Media",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (message.mediaType == "video") {
                                Box(
                                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = "Play Video", tint = Color.White, modifier = Modifier.size(36.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    } else {
                        // Disappearing Media (1 View or 2 Views)
                        Surface(
                            onClick = {
                                if (!isExpired) onViewMedia(message)
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = if (isExpired) Color.Gray.copy(alpha = 0.2f) else ChatPurple.copy(alpha = 0.3f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, if (isExpired) Color.Gray else Color(0xFF00C853)),
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isExpired) Icons.Default.Lock else Icons.Default.RemoveRedEye,
                                    contentDescription = null,
                                    tint = if (isExpired) Color.Gray else Color(0xFF00C853),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = when {
                                            isExpired -> "🔒 Opened • Expired"
                                            message.viewMode == "view_once" -> "👁️ 1 View ${if (message.mediaType == "video") "Video 🎥" else "Photo 📷"}"
                                            else -> "👁️👁️ $viewsRemaining Views Left ${if (message.mediaType == "video") "Video 🎥" else "Photo 📷"}"
                                        },
                                        color = if (isExpired) Color.Gray else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    if (!isExpired) {
                                        Text("Tap to view media", color = Color(0xFF00C853), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                if (message.text.isNotBlank()) {
                    Text(message.text, color = Color.White, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                }
                Text(
                    chatTimestamp(message.timestamp),
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

@Composable
fun ChatInputBar(
    text: String, onTextChange: (String) -> Unit, onSend: () -> Unit,
    onAttachClick: () -> Unit,
    enabled: Boolean = true, sending: Boolean = false
) {
    Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onAttachClick, enabled = enabled) {
            Icon(Icons.Default.Add, "Attach media", tint = ChatPurple, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.width(4.dp))
        TextField(
            value = text, onValueChange = onTextChange, enabled = enabled,
            placeholder = { Text("Message…") }, modifier = Modifier.weight(1f),
            maxLines = 5, shape = RoundedCornerShape(24.dp), colors = chatTextFieldColors()
        )
        IconButton(onClick = onSend, enabled = enabled && text.isNotBlank()) {
            if (sending) CircularProgressIndicator(Modifier.size(24.dp), color = ChatPurple, strokeWidth = 2.dp)
            else Icon(Icons.AutoMirrored.Filled.Send, "Send message",
                tint = if (enabled && text.isNotBlank()) ChatPurple else Color.Gray)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendMediaModal(
    onDismiss: () -> Unit,
    onSendMedia: (mediaUrl: String, mediaType: String, viewMode: String, caption: String) -> Unit
) {
    val context = LocalContext.current
    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var mediaType by remember { mutableStateOf("image") } // "image" or "video"
    var viewMode by remember { mutableStateOf("standard") } // "standard", "view_once", "view_twice"
    var caption by remember { mutableStateOf("") }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUri = uri
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A1A1A),
        title = { Text("Send Media Attachment", color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Media Type Selector (Photo vs Video)
                Row(
                    modifier = Modifier.fillMaxWidth().background(Color(0xFF2A2A2A), RoundedCornerShape(12.dp)).padding(4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Surface(
                        onClick = { mediaType = "image" },
                        shape = RoundedCornerShape(8.dp),
                        color = if (mediaType == "image") ChatPurple else Color.Transparent,
                        modifier = Modifier.weight(1f).height(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Photo 📷", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        onClick = { mediaType = "video" },
                        shape = RoundedCornerShape(8.dp),
                        color = if (mediaType == "video") ChatPurple else Color.Transparent,
                        modifier = Modifier.weight(1f).height(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("Video 🎥", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Gallery Selector Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF2A2A2A))
                        .border(1.5.dp, if (selectedUri != null) Color(0xFF00C853) else Color.Gray, RoundedCornerShape(16.dp))
                        .clickable {
                            galleryLauncher.launch(if (mediaType == "video") "video/*" else "image/*")
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (selectedUri != null) {
                        AsyncImage(
                            model = selectedUri,
                            contentDescription = "Selected Media",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (mediaType == "video") Icons.Default.VideoLibrary else Icons.Default.AddPhotoAlternate,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (mediaType == "video") "Tap to Pick Video from Gallery 🎥" else "Tap to Pick Photo from Gallery 📷",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // View Mode Pills
                Text("Select View Mode", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = viewMode == "standard",
                        onClick = { viewMode = "standard" },
                        label = { Text("Standard 🌐", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChatPurple,
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF2A2A2A),
                            labelColor = Color.Gray
                        )
                    )
                    FilterChip(
                        selected = viewMode == "view_once",
                        onClick = { viewMode = "view_once" },
                        label = { Text("1 View 👁️", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00C853),
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF2A2A2A),
                            labelColor = Color.Gray
                        )
                    )
                    FilterChip(
                        selected = viewMode == "view_twice",
                        onClick = { viewMode = "view_twice" },
                        label = { Text("2 Views 👁️👁️", fontSize = 11.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFF00C853),
                            selectedLabelColor = Color.White,
                            containerColor = Color(0xFF2A2A2A),
                            labelColor = Color.Gray
                        )
                    )
                }

                // Caption
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    placeholder = { Text("Add caption (optional)...", color = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        cursorColor = ChatPurple,
                        focusedBorderColor = ChatPurple
                    )
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val urlToUse = selectedUri?.toString() ?: "https://picsum.photos/seed/chat_media_${System.currentTimeMillis()}/800/800"
                    onSendMedia(urlToUse, mediaType, viewMode, caption)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ChatPurple)
            ) {
                Text("Send Media 🚀", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}

@Composable
fun FullScreenMediaViewer(
    message: ChatMessage,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable { onClose() },
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = parseMediaModel(message.mediaUrl),
            contentDescription = "Full Screen Media",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(32.dp))
        }

        if (message.viewMode != "standard") {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(24.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(
                    text = if (message.viewMode == "view_once") "👁️ View Once Media — Will self-destruct on exit" else "👁️👁️ View Twice Media — Self-destructing mode active",
                    color = Color(0xFF00C853),
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun chatTextFieldColors() = TextFieldDefaults.colors(
    focusedContainerColor = ChatSurface, unfocusedContainerColor = ChatSurface,
    disabledContainerColor = ChatSurface, focusedIndicatorColor = Color.Transparent,
    unfocusedIndicatorColor = Color.Transparent, disabledIndicatorColor = Color.Transparent,
    focusedTextColor = Color.White, unfocusedTextColor = Color.White, disabledTextColor = Color.LightGray,
    focusedPlaceholderColor = Color.Gray, unfocusedPlaceholderColor = Color.Gray, cursorColor = ChatPurple
)

private fun chatTimestamp(timestamp: Long): String {
    val date = Date(timestamp)
    val day = SimpleDateFormat("yyyyMMdd", Locale.ROOT)
    return if (day.format(date) == day.format(Date())) DateFormat.getTimeInstance(DateFormat.SHORT).format(date)
        else SimpleDateFormat("MMM d", Locale.getDefault()).format(date)
}
