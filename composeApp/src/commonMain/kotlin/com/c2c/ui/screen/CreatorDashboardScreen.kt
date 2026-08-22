package com.c2c.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import com.c2c.model.*
import com.c2c.ui.component.*
import com.c2c.ui.theme.C2CSurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorDashboardScreen(
    reputationScore: ReputationScore,
    earnings: CreatorEarnings,
    onBackClick: () -> Unit,
    onPayoutClick: () -> Unit
) {
    val scrollState = rememberScrollState()
    Scaffold(
        containerColor = Color.Black,
        topBar = {
            C2CTopAppBar(
                title = "Creator Dashboard",
                showBackButton = true,
                onBackClick = onBackClick
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Reputation Card
            ReputationOverviewCard(reputationScore)
            
            // Earnings Card
            EarningsOverviewCard(earnings, onPayoutClick)
            
            // Content Insights
            Text(text = "Content Insights", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            PerformanceMetricsGrid()
            
            // Violations (Integrity)
            if (reputationScore.violationHistory.isNotEmpty()) {
                ViolationHistoryCard(reputationScore.violationHistory)
            }
            
            // Quick Actions
            QuickActionsCard()
        }
    }
}

@Composable
fun ReputationOverviewCard(score: ReputationScore) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A)),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "Current RS", style = MaterialTheme.typography.labelMedium, color = Color.Gray)
                    Text(text = score.currentScore.kFormat(), style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Black, color = Color(0xFF00C853))
                }
                C2CRankBadge(score.rank)
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(text = "Growth to ${score.nextRank?.label ?: "Max"}", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { score.rankProgress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = Color(0xFF00C853),
                trackColor = Color(0xFF2A2A2A)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                RPDetail(label = "Earned RP", value = score.totalPositiveRP.kFormat(), color = Color(0xFF00C853), modifier = Modifier.weight(1f))
                RPDetail(label = "Lost RP", value = score.totalNegativeRP.kFormat(), color = Color.Red, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun RPDetail(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
fun EarningsOverviewCard(earnings: CreatorEarnings, onPayoutClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = "Earnings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                EarningItem(label = "Gems Received", value = "💎 ${earnings.totalGemsReceived.kFormat()}")
                EarningItem(label = "Total Earned", value = "₹${earnings.totalInrEarned.formatCurrency()}")
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "Pending Payout", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text(text = "₹${earnings.pendingPayout.formatCurrency()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Button(
                    onClick = onPayoutClick,
                    enabled = earnings.pendingPayout >= 100,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00C853))
                ) {
                    Text(text = "Withdraw")
                }
            }
        }
    }
}

@Composable
fun EarningItem(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
    }
}

@Composable
fun PerformanceMetricsGrid() {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        MetricCard(title = "Views", value = "2.4M", trend = "+12%", modifier = Modifier.weight(1f))
        MetricCard(title = "Engagement", value = "4.2%", trend = "+0.5%", modifier = Modifier.weight(1f))
    }
}

@Composable
fun MetricCard(title: String, value: String, trend: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A1A))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
            Text(text = trend, style = MaterialTheme.typography.labelSmall, color = Color(0xFF00C853))
        }
    }
}

@Composable
fun ViolationHistoryCard(violations: List<Violation>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF2A1A1A))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = "Integrity Report", style = MaterialTheme.typography.titleSmall, color = Color.Red)
            violations.forEach { violation ->
                Row(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(text = "• ${violation.type.name}: ", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                    Text(text = "${violation.penalty} RP", color = Color.Red, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun QuickActionsCard() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(text = "Quick Actions", style = MaterialTheme.typography.titleSmall, color = Color.White)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionIcon(icon = Icons.Default.Add, label = "Post", modifier = Modifier.weight(1f))
            ActionIcon(icon = Icons.Default.TrendingUp, label = "Analytics", modifier = Modifier.weight(1f))
            ActionIcon(icon = Icons.Default.EmojiEvents, label = "Rank Up", modifier = Modifier.weight(1f))
            ActionIcon(icon = Icons.Default.HelpOutline, label = "Support", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun ActionIcon(icon: ImageVector, label: String, modifier: Modifier = Modifier) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
        Surface(
            modifier = Modifier.size(56.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF1A1A1A)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = Color.White)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White)
    }
}

private fun Long.kFormat(): String = when {
    this >= 1_000_000 -> "%.1fM".format(this / 1_000_000.0)
    this >= 1_000 -> "%.1fK".format(this / 1_000.0)
    else -> this.toString()
}

private fun Double.formatCurrency(): String = "%,.2f".format(this)
