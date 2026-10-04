package com.c2c.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c2c.model.*
import com.c2c.ui.component.C2CIconButton
import com.c2c.ui.component.C2CTopAppBar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GardenScreen(
    modifier: Modifier = Modifier,
    garden: BloomGarden,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var mockGardenState by remember { mutableStateOf(garden) }

    Scaffold(
        modifier = modifier,
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            C2CTopAppBar(
                title = "Your Garden",
                showBackButton = true,
                onBackClick = onBackClick,
                onNotificationsClick = { /* Show Garden Notifications */ },
                onProfileClick = null,
                actions = {
                    C2CIconButton(icon = Icons.Default.Share, onClick = onShareClick)
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
        ) {
            // Season & Biome Info
            SeasonInfoCard(season = mockGardenState.season, biome = mockGardenState.currentBiome)
            
            // The Garden Grid
            if (mockGardenState.blooms.isEmpty()) {
                EmptyGardenView()
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    items(mockGardenState.blooms) { bloom ->
                        ClaymorphicBloomItem(
                            bloom = bloom,
                            onWaterClick = {
                                scope.launch {
                                    snackbarHostState.showSnackbar("You watered ${bloom.creatorUsername}'s bloom!")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClaymorphicBloomItem(bloom: Bloom, onWaterClick: () -> Unit) {
    // Determine visual state based on mock RS deltas for demonstration
    // In a real app, this would come from the Bloom object
    val rsDelta = remember { ((-10000..15000).random()) }
    
    val visualStage = when {
        rsDelta <= -7000 -> GrowthStage.Wilting
        rsDelta >= 10000 -> GrowthStage.Blooming
        rsDelta >= 2000 -> GrowthStage.Sprouting
        else -> GrowthStage.Seed
    }

    LaunchedEffect(rsDelta) {
        if (rsDelta <= -7000) {
            // Simulate a notification
            triggerLocalNotification("Garden Alert", "${bloom.creatorUsername}'s plant is wilting! Send some gems to help.") { }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .claymorphicCard()
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(100.dp)
                .padding(8.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // Claymorphic Pot
            Box(
                modifier = Modifier
                    .size(60.dp, 40.dp)
                    .claymorphicPot(Color(0xFF8D6E63))
            )
            
            // Plant Growth
            Box(modifier = Modifier.padding(bottom = 30.dp)) {
                PlantVisual(stage = visualStage)
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text(
            text = "@${bloom.creatorUsername}",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 8.dp)
        ) {
            IconButton(
                onClick = onWaterClick,
                modifier = Modifier
                    .size(32.dp)
                    .background(Color(0xFF2196F3).copy(alpha = 0.2f), CircleShape)
            ) {
                Icon(Icons.Default.WaterDrop, contentDescription = "Water", tint = Color(0xFF2196F3), modifier = Modifier.size(16.dp))
            }
            
            Surface(
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (rsDelta >= 0) "+${rsDelta/1000}k RS" else "${rsDelta/1000}k RS",
                    color = if (rsDelta >= 0) Color(0xFF00C853) else Color.Red,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PlantVisual(stage: GrowthStage) {
    when (stage) {
        GrowthStage.Wilting -> Text(text = "🥀", fontSize = 40.sp)
        GrowthStage.Blooming -> {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "🌸", fontSize = 36.sp)
                Text(text = "🌿", fontSize = 24.sp)
            }
        }
        GrowthStage.Sprouting -> Text(text = "🌱", fontSize = 32.sp)
        else -> Text(text = "🌰", fontSize = 20.sp)
    }
}

// Claymorphic Modifiers
fun Modifier.claymorphicCard(): Modifier = this
    .shadow(
        elevation = 8.dp,
        shape = RoundedCornerShape(28.dp),
        ambientColor = Color.Black.copy(alpha = 0.5f),
        spotColor = Color.Black.copy(alpha = 0.8f)
    )
    .background(Color(0xFF2A2A2A), RoundedCornerShape(28.dp))
    .drawBehind {
        // Inner shadow effect
        drawCircle(
            color = Color.White.copy(alpha = 0.05f),
            radius = size.minDimension / 1.5f,
            center = Offset(20f, 20f)
        )
    }

fun Modifier.claymorphicPot(baseColor: Color): Modifier = this
    .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
    .background(
        Brush.verticalGradient(
            colors = listOf(baseColor.copy(alpha = 0.8f), baseColor)
        )
    )
    .drawBehind {
        // Light highlight
        drawRect(
            color = Color.White.copy(alpha = 0.2f),
            topLeft = Offset(4f, 4f),
            size = size.copy(width = size.width - 8f, height = 4f)
        )
    }

@Composable
fun SeasonInfoCard(season: Season, biome: BiomeType) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .claymorphicCard(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(28.dp)
    ) {
        Row(
            modifier = Modifier.padding(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = season.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                Text(text = "Biome: ${biome.name}", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
            }
            Surface(
                modifier = Modifier.size(56.dp),
                shape = CircleShape,
                color = Color(0xFF9575CD).copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(text = "🌿", fontSize = 28.sp)
                }
            }
        }
    }
}

@Composable
fun EmptyGardenView() {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "🌱", fontSize = 80.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Your garden is empty",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Save posts or interact deeply with creators to plant your first bloom.",
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
    }
}