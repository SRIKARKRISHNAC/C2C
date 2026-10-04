package com.c2c.ui.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun C2CTopAppBar(
    title: String = "C2C",
    modifier: Modifier = Modifier,
    showBackButton: Boolean = false,
    onBackClick: (() -> Unit)? = null,
    onProfileClick: (() -> Unit)? = null,
    onNotificationsClick: (() -> Unit)? = null,
    notificationCount: Int = 0,
    onGemsClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    CenterAlignedTopAppBar(
        modifier = modifier,
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (title == "C2C") 28.sp else 20.sp,
                color = Color.White
            )
        },
        navigationIcon = {
            if (showBackButton) {
                C2CIconButton(icon = Icons.Default.ArrowBack, onClick = onBackClick ?: {})
            } else {
                IconButton(onClick = { /* Menu */ }) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(RoundedCornerShape(8.dp))
                    ) {
                        Image(
                            painter = painterResource(com.c2c.R.drawable.logo),
                            contentDescription = "Logo",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
        },
        actions = {
            if (onNotificationsClick != null || onProfileClick != null || onGemsClick != null) {
                onGemsClick?.let {
                    C2CIconButton(
                        icon = Icons.Default.Diamond,
                        onClick = it,
                        tint = Color(0xFFB9F2FF)
                    )
                }
                onNotificationsClick?.let {
                    BadgedBox(
                        badge = {
                            if (notificationCount > 0) {
                                Badge(containerColor = Color.Red, contentColor = Color.White) {
                                    Text(text = if (notificationCount > 99) "99+" else notificationCount.toString())
                                }
                            }
                        }
                    ) {
                        C2CIconButton(
                            icon = Icons.Default.NotificationsNone,
                            onClick = it,
                            tint = Color.White
                        )
                    }
                }
                onProfileClick?.let {
                    IconButton(onClick = it) {
                        C2CAvatar(
                            imageUrl = null,
                            name = "User",
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            } else {
                actions()
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = Color.Black,
            titleContentColor = Color.White
        )
    )
}

@Composable
fun C2CSearchBar(
    modifier: Modifier = Modifier,
    hint: String = "search....",
    onSearchClick: () -> Unit = {}
) {
    Box(modifier = modifier
        .fillMaxWidth()
        .height(50.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(Color(0xFF1A1A1A))
        .clickable { onSearchClick() }
        .padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                Icons.Default.Search,
                contentDescription = "Search",
                tint = Color.Gray,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(text = hint, color = Color.Gray, fontSize = 16.sp)
        }
    }
}

@Composable
fun C2CAvatar(
    imageUrl: String?,
    name: String,
    modifier: Modifier = Modifier.size(40.dp),
    showBorder: Boolean = false
) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.White)
    ) {
        if (imageUrl != null) {
            AsyncImage(
                model = imageUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                Icons.Default.Person,
                contentDescription = name,
                modifier = Modifier.fillMaxSize().padding(4.dp),
                tint = Color.Black
            )
        }
        if (showBorder) {
            Box(modifier = Modifier.fillMaxSize().border(width = 2.dp, color = Color(0xFF00C853), shape = CircleShape))
        }
    }
}

@Composable
fun C2CButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: ButtonVariant = ButtonVariant.Primary,
    isLoading: Boolean = false
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f)

    val colors = when (variant) {
        ButtonVariant.Primary -> ButtonDefaults.buttonColors(
            containerColor = Color(0xFF00C853),
            contentColor = Color.White
        )
        ButtonVariant.Secondary -> ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
        ButtonVariant.Outlined -> ButtonDefaults.outlinedButtonColors(
            contentColor = Color(0xFF00C853)
        )
        ButtonVariant.Text -> ButtonDefaults.textButtonColors(
            contentColor = Color(0xFF00C853)
        )
    }

    val buttonModifier = if (variant == ButtonVariant.Outlined) {
        modifier.border(1.dp, Color(0xFF00C853), RoundedCornerShape(8.dp))
    } else {
        modifier
    }

    Button(
        onClick = onClick,
        modifier = buttonModifier
            .graphicsLayer(scaleX = scale, scaleY = scale),
        enabled = enabled && !isLoading,
        colors = colors,
        shape = RoundedCornerShape(8.dp),
        interactionSource = interactionSource,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = Color.White,
                strokeWidth = 2.dp
            )
        } else {
            Text(text = text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun C2CIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Color.White,
    contentDescription: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.85f else 1f)

    IconButton(
        onClick = onClick,
        modifier = modifier.graphicsLayer(scaleX = scale, scaleY = scale),
        interactionSource = interactionSource
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint)
    }
}

enum class ButtonVariant { Primary, Secondary, Outlined, Text }

@Composable
fun C2CRankBadge(rank: com.c2c.model.CreatorRank, modifier: Modifier = Modifier) {
    val (color, textColor) = when (rank) {
        com.c2c.model.CreatorRank.Bronze -> Color(0xFFCD7F32) to Color.White
        com.c2c.model.CreatorRank.Silver -> Color(0xFFC0C0C0) to Color.Black
        com.c2c.model.CreatorRank.Gold -> Color(0xFFFFD700) to Color.Black
        com.c2c.model.CreatorRank.Platinum -> Color(0xFFE5E4E2) to Color.Black
        com.c2c.model.CreatorRank.Diamond -> Color(0xFFB9F2FF) to Color.Black
        com.c2c.model.CreatorRank.Elite -> Color(0xFFD8B4FE) to Color.Black
        com.c2c.model.CreatorRank.Legendary -> Color(0xFFFF6B6B) to Color.White
        com.c2c.model.CreatorRank.Icon -> Color(0xFF6366F1) to Color.White
    }
    
    Card(
        modifier = modifier.padding(2.dp),
        colors = CardDefaults.cardColors(containerColor = color),
        shape = RoundedCornerShape(4.dp)
    ) {
        Text(
            text = rank.label,
            fontWeight = FontWeight.Bold,
            fontSize = 9.sp,
            color = textColor,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareBottomSheet(
    onDismiss: () -> Unit,
    onShareToUser: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()
    var customUserHandle by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF1A1A1A),
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Share Content",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Enter recipient handle or user ID",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = customUserHandle,
                onValueChange = { customUserHandle = it },
                placeholder = { Text("e.g. srikarkrishna", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    cursorColor = Color(0xFF00C853),
                    focusedBorderColor = Color(0xFF00C853)
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (customUserHandle.isNotBlank()) {
                        onShareToUser(customUserHandle.trim())
                        onDismiss()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853)),
                enabled = customUserHandle.isNotBlank()
            ) {
                Text("Send Message 🚀", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

fun String.initials(): String {
    return this.split(" ").joinToString("") { it.firstOrNull().toString() }.uppercase().take(2)
}