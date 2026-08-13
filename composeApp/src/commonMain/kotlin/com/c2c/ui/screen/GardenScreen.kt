package com.c2c.ui.screen

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c2c.model.*
import com.c2c.ui.component.C2CIconButton
import com.c2c.ui.component.C2CTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GardenScreen(
    garden: BloomGarden,
    onBackClick: () -> Unit,
    onShareClick: () -> Unit
) {
    Scaffold(
        topBar = {
            C2CTopAppBar(
                title = "Your Garden",
                showBackButton = true,
                onBackClick = onBackClick,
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
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        )
                    )
                )
        ) {
            // Season & Biome Info
            SeasonInfoCard(season = garden.season, biome = garden.currentBiome)
            
            // The Garden Grid
            if (garden.blooms.isEmpty()) {
                EmptyGardenView()
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(100.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(garden.blooms) { bloom ->
                        BloomItem(bloom = bloom)
                    }
                }
            }
        }
    }
}

@Composable
fun SeasonInfoCard(season: Season, biome: BiomeType) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(text = season.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(text = "Biome: ${biome.name}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🌿", fontSize = 20.sp)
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
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Save posts or interact deeply with creators to plant your first bloom.",
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun BloomItem(bloom: Bloom) {
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .graphicsLayer(rotationZ = if (bloom.isWilted) 0f else rotation),
            contentAlignment = Alignment.Center
        ) {
            // Bloom Visualization based on stage
            when (bloom.growthStage) {
                GrowthStage.Seed -> Text(text = "🌰", fontSize = 24.sp)
                GrowthStage.Sprouting -> Text(text = "🌱", fontSize = 32.sp)
                GrowthStage.Growing -> Text(text = "🌿", fontSize = 40.sp)
                GrowthStage.Blooming -> BloomFlower(bloom.creatorRank)
                GrowthStage.Cascading -> Text(text = "🌸✨", fontSize = 48.sp)
                GrowthStage.Steady -> BloomFlower(bloom.creatorRank, alpha = 0.8f)
                GrowthStage.Wilting -> Text(text = "🥀", fontSize = 40.sp)
                GrowthStage.Fossil -> Text(text = "🪨", fontSize = 40.sp)
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = bloom.creatorUsername,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "Day ${bloom.ageInDays}",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun BloomFlower(rank: CreatorRank, alpha: Float = 1f) {
    val color = when (rank) {
        CreatorRank.Bronze -> Color(0xFFCD7F32)
        CreatorRank.Silver -> Color(0xFFC0C0C0)
        CreatorRank.Gold -> Color(0xFFFFD700)
        CreatorRank.Platinum -> Color(0xFFE5E4E2)
        CreatorRank.Diamond -> Color(0xFFB9F2FF)
        CreatorRank.Elite -> Color(0xFFD8B4FE)
        CreatorRank.Legendary -> Color(0xFFFF6B6B)
        CreatorRank.Icon -> Color(0xFF6366F1)
    }
    
    Box(
        modifier = Modifier
            .size(60.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha)),
        contentAlignment = Alignment.Center
    ) {
        Text(text = "🌸", fontSize = 32.sp)
    }
}