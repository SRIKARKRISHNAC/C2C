package com.c2c.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c2c.model.Genre
import com.c2c.ui.component.C2CTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenreSelectionScreen(
    onBackClick: () -> Unit
) {
    val genres = remember {
        listOf(
            Genre("g1", "Gaming"),
            Genre("g2", "Technology"),
            Genre("g3", "Entertainment"),
            Genre("g4", "Lifestyle"),
            Genre("g5", "Education"),
            Genre("g6", "Sports"),
            Genre("g7", "Art"),
            Genre("g8", "Food"),
            Genre("g9", "Valorant", "g1"),
            Genre("g10", "Artificial Intelligence", "g2")
        )
    }

    val selectedWeights = remember {
        mutableStateMapOf(
            "g1" to 2.0, "g2" to 3.0, "g3" to 1.0, "g4" to 1.0,
            "g5" to 2.0, "g6" to 1.0, "g7" to 1.0, "g8" to 1.0
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        containerColor = Color.Black,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            C2CTopAppBar(
                title = "Reels Genre Preferences",
                showBackButton = true,
                onBackClick = onBackClick
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color.Black)
                .padding(16.dp)
        ) {
            Text(
                text = "Customize Your Reels Feed (PRD 6.2)",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Select genres you want to prioritize. Content from selected genres will be ranked higher.",
                color = Color.Gray,
                fontSize = 13.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(genres) { genre ->
                    val weight = selectedWeights[genre.id] ?: 0.0
                    val isSubgenre = genre.parentId != null

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = if (isSubgenre) 24.dp else 0.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF1A1A1A),
                        border = if (weight > 0.0) androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF9575CD)) else null
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = genre.name,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = if (isSubgenre) 14.sp else 16.sp
                                )
                                Text(
                                    text = when {
                                        weight >= 3.0 -> "High Priority ⭐⭐⭐"
                                        weight >= 2.0 -> "Medium Priority ⭐⭐"
                                        weight >= 1.0 -> "Normal Priority ⭐"
                                        else -> "Muted"
                                    },
                                    color = if (weight > 0) Color(0xFFCE93D8) else Color.Gray,
                                    fontSize = 12.sp
                                )
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = weight == 3.0,
                                    onClick = { selectedWeights[genre.id] = 3.0 },
                                    label = { Text("High", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF9575CD),
                                        selectedLabelColor = Color.White
                                    )
                                )
                                FilterChip(
                                    selected = weight == 1.0,
                                    onClick = { selectedWeights[genre.id] = 1.0 },
                                    label = { Text("Normal", fontSize = 11.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF333333),
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9575CD)),
                shape = RoundedCornerShape(25.dp)
            ) {
                Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Genre Preferences", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
