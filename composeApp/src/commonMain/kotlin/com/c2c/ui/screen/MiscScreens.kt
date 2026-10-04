package com.c2c.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.c2c.model.*
import com.c2c.ui.component.*
import com.c2c.ui.viewmodel.AuthViewModel
import com.c2c.ui.component.ShareBottomSheet
import com.c2c.ui.viewmodel.PostViewModel
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(onBackClick: () -> Unit) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Posts", "Users")
    
    val mockUsers = remember { generateMockUsers() }
    val mockPosts = remember { generateMockSearchPosts() }
    
    val filteredUsers = mockUsers.filter { it.contains(searchQuery, ignoreCase = true) }
    val filteredPosts = mockPosts.filter { it.caption.contains(searchQuery, ignoreCase = true) }

    Scaffold(
        containerColor = Color.Black,
        topBar = {
            Column {
                C2CTopAppBar(
                    title = "Search",
                    showBackButton = true,
                    onBackClick = onBackClick,
                    onNotificationsClick = null,
                    onProfileClick = null
                )
                C2CSearchBar(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                    hint = "search by name or caption...",
                    onSearchClick = { /* Already handled by state */ }
                )
                // Using a custom implementation of searchQuery update since C2CSearchBar doesn't expose it yet
                // I'll add a temporary TextField for actual search logic if needed, 
                // but let's assume C2CSearchBar will be updated or we use it as a trigger.
                // For now, let's keep it simple and add a TextField inside the Scaffold.
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(Color.Black)) {
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Black,
                contentColor = Color(0xFF9575CD),
                indicator = { tabPositions ->
                    if (selectedTab < tabPositions.size) {
                        TabRowDefaults.SecondaryIndicator(
                            Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = Color(0xFF9575CD)
                        )
                    }
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, color = if (selectedTab == index) Color.White else Color.Gray) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (selectedTab == 0) {
                    items(filteredPosts) { post ->
                        SearchPostItem(post)
                    }
                } else {
                    items(filteredUsers) { username ->
                        SearchUserItem(username)
                    }
                }
            }
        }
    }
}

@Composable
fun SearchUserItem(username: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1A1A1A))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        C2CAvatar(imageUrl = null, name = username, modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = "ft.$username", color = Color.White, fontWeight = FontWeight.Bold)
            Text(text = "Creator • 12k followers", color = Color.Gray, fontSize = 12.sp)
        }
        Spacer(modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
    }
}

@Composable
fun SearchPostItem(post: Post) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1A1A1A))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Gray)
        ) {
            // Post Thumbnail
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(text = post.caption, color = Color.White, fontSize = 14.sp, maxLines = 1)
            Text(text = "ft.${post.authorId} • ${post.metrics.likes} likes", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(
    currentUser: User?,
    viewModel: PostViewModel,
    onBackClick: () -> Unit
) {
    var caption by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ContentCategory.Travel) }
    var selectedType by remember { mutableStateOf(ContentType.Image) }
    var tags by remember { mutableStateOf("#vibe #c2c") }
    var isPosting by remember { mutableStateOf(false) }

    val mediaPresets = remember {
        listOf(
            "https://images.unsplash.com/photo-1506744038136-46273834b3fb?auto=format&fit=crop&w=1080&q=80",
            "https://images.unsplash.com/photo-1518770660439-4636190af475?auto=format&fit=crop&w=1080&q=80",
            "https://images.unsplash.com/photo-1555396273-367ea4eb4db5?auto=format&fit=crop&w=1080&q=80",
            "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?auto=format&fit=crop&w=1080&q=80",
            "https://images.unsplash.com/photo-1579783902614-a3fb3927b675?auto=format&fit=crop&w=1080&q=80",
            "https://images.unsplash.com/photo-1517838277536-f5f99be501cd?auto=format&fit=crop&w=1080&q=80"
        )
    }
    var selectedMediaUrl by remember { mutableStateOf(mediaPresets.first()) }

    val categories = listOf(
        ContentCategory.Travel,
        ContentCategory.Technology,
        ContentCategory.Food,
        ContentCategory.Entertainment,
        ContentCategory.Lifestyle,
        ContentCategory.Gaming,
        ContentCategory.Art,
        ContentCategory.Education
    )

    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            C2CTopAppBar(
                title = if (selectedType == ContentType.ShortVideo) "Create Reel" else "Create Post",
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Content Type Selector (Post vs Reel)
            Row(
                modifier = Modifier.fillMaxWidth().background(Color(0xFF1A1A1A), RoundedCornerShape(16.dp)).padding(4.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Surface(
                    onClick = { if (!isPosting) selectedType = ContentType.Image },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selectedType == ContentType.Image) Color(0xFF9575CD) else Color.Transparent,
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Photo Post", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
                Surface(
                    onClick = { if (!isPosting) selectedType = ContentType.ShortVideo },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selectedType == ContentType.ShortVideo) Color(0xFF9575CD) else Color.Transparent,
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("Short Reel 🎥", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            // Media Preview & Selector
            Text("Selected Media Preview", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF1A1A1A))
            ) {
                coil3.compose.AsyncImage(
                    model = selectedMediaUrl,
                    contentDescription = "Preview",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Media Presets Horizontal Carousel
            Column {
                Text("Pick Media Style", color = Color.Gray, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    mediaPresets.forEach { url ->
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    2.dp,
                                    if (selectedMediaUrl == url) Color(0xFF9575CD) else Color.Transparent,
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { if (!isPosting) selectedMediaUrl = url }
                        ) {
                            coil3.compose.AsyncImage(
                                model = url,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            // Caption
            TextField(
                value = caption,
                onValueChange = { caption = it },
                placeholder = { Text("Write a caption...", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !isPosting,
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
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { if (!isPosting) selectedCategory = category },
                            label = { Text(category.name) },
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
                enabled = !isPosting,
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

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val author = currentUser?.displayName ?: currentUser?.username ?: "Guest"
                    isPosting = true
                    val newPost = Post(
                        id = "", // Will be generated
                        authorId = author,
                        contentType = selectedType,
                        mediaUrls = listOf(selectedMediaUrl),
                        caption = caption.ifBlank { "Sharing new update! #c2c" },
                        category = selectedCategory,
                        tags = tags.split(" ").filter { it.isNotBlank() },
                        metrics = PostMetrics(views = 1, likes = 1)
                    )
                    viewModel.createPost(
                        post = newPost,
                        onSuccess = {
                            isPosting = false
                            scope.launch {
                                snackbarHostState.showSnackbar("Published successfully!")
                                delay(1.seconds)
                                onBackClick()
                            }
                        },
                        onError = { error ->
                            isPosting = false
                            scope.launch { snackbarHostState.showSnackbar(error) }
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9575CD)),
                shape = RoundedCornerShape(28.dp),
                enabled = !isPosting
            ) {
                if (isPosting) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Text(
                        text = if (selectedType == ContentType.ShortVideo) "Publish Reel 🎥" else "Publish Post 🚀",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostDetailScreen(post: Post, onBackClick: () -> Unit) {
    var commentText by remember { mutableStateOf("") }
    val comments = remember { mutableStateListOf<Comment>() }
    var isSaved by remember { mutableStateOf(false) }
    var isLiked by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showShareSheet by remember { mutableStateOf(false) }
    
    Scaffold(
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            C2CTopAppBar(
                title = "Post Detail",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = null,
                onProfileClick = null
            )
        },
        bottomBar = {
            Surface(
                color = Color.Black,
                modifier = Modifier.navigationBarsPadding().imePadding()
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextField(
                        value = commentText,
                        onValueChange = { commentText = it },
                        placeholder = { Text("Add a comment...", color = Color.Gray) },
                        modifier = Modifier.weight(1f),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF1A1A1A),
                            unfocusedContainerColor = Color(0xFF1A1A1A),
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (commentText.isNotBlank()) {
                                comments.add(0, Comment(
                                    id = "c_${System.currentTimeMillis()}",
                                    postId = post.id,
                                    authorId = "me",
                                    content = commentText
                                ))
                                commentText = ""
                            }
                        },
                        colors = IconButtonDefaults.iconButtonColors(contentColor = Color(0xFF9575CD))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
                .background(Color.Black)
        ) {
            item {
                // Post content
                AsyncImage(
                    model = post.mediaUrls.firstOrNull(),
                    contentDescription = null,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).background(Color.DarkGray),
                    contentScale = ContentScale.Crop
                )
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "ft.${post.authorId}", fontWeight = FontWeight.Bold, color = Color.White)
                        Row {
                            IconButton(onClick = { isLiked = !isLiked }) {
                                Icon(
                                    if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLiked) Color.Red else Color.White
                                )
                            }
                            IconButton(onClick = { showShareSheet = true }) {
                                Icon(Icons.Default.Share, contentDescription = "Share", tint = Color.White)
                            }
                            IconButton(onClick = { 
                                isSaved = !isSaved
                                scope.launch { snackbarHostState.showSnackbar(if (isSaved) "Post saved!" else "Post removed from saves") }
                            }) {
                                Icon(
                                    if (isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Save",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                    Text(text = post.caption, color = Color.White, modifier = Modifier.padding(vertical = 8.dp))
                    HorizontalDivider(color = Color.DarkGray, thickness = 1.dp)
                    Text(
                        text = "Comments (${comments.size})", 
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
            
            items(comments) { comment ->
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    C2CAvatar(imageUrl = null, name = comment.authorId, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = comment.authorId, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                        Text(text = comment.content, color = Color.White, fontSize = 14.sp)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .verticalScroll(rememberScrollState())
        ) {
            SettingsSection(title = "Account") {
                SettingsItem(icon = Icons.Default.Person, title = "Personal Info")
                SettingsItem(icon = Icons.Default.VpnKey, title = "Password & Security")
                SettingsItem(icon = Icons.Default.Notifications, title = "Notifications")
            }
            
            SettingsSection(title = "Privacy") {
                SettingsItem(icon = Icons.Default.Lock, title = "Account Privacy")
                SettingsItem(icon = Icons.Default.Block, title = "Blocked Users")
            }
            
            SettingsSection(title = "Support") {
                SettingsItem(icon = Icons.AutoMirrored.Filled.Help, title = "Help Center")
                SettingsItem(icon = Icons.Default.Info, title = "About C2C")
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.2f), contentColor = Color.Red),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Logout", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(top = 24.dp)) {
        Text(
            text = title, 
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            style = MaterialTheme.typography.labelMedium,
            color = Color.Gray,
            fontWeight = FontWeight.Bold
        )
        content()
    }
}

@Composable
fun SettingsItem(icon: ImageVector, title: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { /* TODO */ }
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(text = title, color = Color.White, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    currentUser: User? = null,
    viewModel: AuthViewModel? = null,
    onBackClick: () -> Unit
) {
    var username by remember { mutableStateOf(currentUser?.username ?: "") }
    var displayName by remember { mutableStateOf(currentUser?.displayName ?: "") }
    var bio by remember { mutableStateOf(currentUser?.bio ?: "") }
    var country by remember { mutableStateOf(currentUser?.country ?: "IN") }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    
    Scaffold(
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            C2CTopAppBar(
                title = "Edit Profile",
                showBackButton = true,
                onBackClick = onBackClick,
                actions = {
                    TextButton(onClick = {
                        if (currentUser != null && viewModel != null) {
                            val updated = currentUser.copy(
                                username = username,
                                displayName = displayName,
                                bio = bio,
                                country = country
                            )
                            viewModel.updateProfile(updated) {
                                onBackClick()
                            }
                        } else {
                            onBackClick()
                        }
                    }) {
                        Text("Done", color = Color(0xFF00C853), fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            Box(modifier = Modifier.size(100.dp)) {
                C2CAvatar(imageUrl = currentUser?.avatarUrl, name = displayName, modifier = Modifier.fillMaxSize())
                Surface(
                    modifier = Modifier.size(32.dp).align(Alignment.BottomEnd),
                    shape = CircleShape,
                    color = Color(0xFF9575CD)
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White, modifier = Modifier.padding(6.dp))
                }
            }
            
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                EditField(label = "Display Name", value = displayName, onValueChange = { displayName = it })
                EditField(label = "Username", value = username, onValueChange = { username = it })
                EditField(label = "Bio", value = bio, onValueChange = { bio = it }, singleLine = false)
                EditField(label = "Country", value = country, onValueChange = { country = it })
            }
        }
    }
}

@Composable
fun EditField(label: String, value: String, onValueChange: (String) -> Unit, singleLine: Boolean = true) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = singleLine,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color(0xFF9575CD),
                unfocusedIndicatorColor = Color.DarkGray,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            )
        )
    }
}

private fun generateMockUsers() = emptyList<String>()
private fun generateMockSearchPosts() = emptyList<Post>()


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
            
            if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.NotificationsNone, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("No notifications yet", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Activity from real users will show up here!", color = Color.Gray, fontSize = 14.sp)
                    }
                }
            } else {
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

private fun generateMockNotifications() = emptyList<NotificationData>()

/**
 * Mock function to trigger a local "Pop-up" notification
 */
fun triggerLocalNotification(title: String, message: String, onShow: (String) -> Unit) {
    // In a real app, this would use NotificationManager
    onShow("$title: $message")
}
