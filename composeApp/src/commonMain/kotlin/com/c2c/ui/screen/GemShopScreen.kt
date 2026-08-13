package com.c2c.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.c2c.model.GemPackage
import com.c2c.ui.component.C2CButton
import com.c2c.ui.component.C2CTopAppBar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GemShopScreen(
    currentGems: Int,
    packages: List<GemPackage>,
    onBackClick: () -> Unit,
    onPurchaseClick: (GemPackage) -> Unit
) {
    Scaffold(
        topBar = {
            C2CTopAppBar(
                title = "Gem Shop",
                showBackButton = true,
                onBackClick = onBackClick
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Current balance
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Your Balance", fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                        Text(text = "$currentGems 💎", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                    Text(text = "Top Up", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
            
            Text(
                text = "Choose a Package",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
            
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(packages) { pkg ->
                    GemPackageItem(pkg = pkg, onPurchaseClick = onPurchaseClick)
                }
            }
        }
    }
}

@Composable
fun GemPackageItem(pkg: GemPackage, onPurchaseClick: (GemPackage) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (pkg.isPopular) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = pkg.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (pkg.isPopular) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "POPULAR",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
                Text(text = "${pkg.totalGems} Gems", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (pkg.bonusGems > 0) {
                    Text(text = "+${pkg.bonusGems} bonus included", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
            
            Button(
                onClick = { onPurchaseClick(pkg) },
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(text = "₹${pkg.priceInr}", fontWeight = FontWeight.Bold)
            }
        }
    }
}