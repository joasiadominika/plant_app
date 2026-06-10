package com.example.plantmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.plantmate.R
import androidx.navigation.NavController
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.clickable
import com.example.plantmate.viewmodel.PlantViewModel
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Design tokens
private val BgPage        = Color(0xFFF7F5F0)
private val BgCard        = Color.White
private val BgNavBar      = Color(0xFF3B3830)   // lighter than before — warm dark olive
private val BgNavActive   = Color(0xFF4A6741)
private val TextPrimary   = Color(0xFF2C2A25)
private val TextMuted     = Color(0xFF8C8880)
private val TextNavActive = Color(0xFFA8C8A0)
private val TextNavIdle   = Color(0xFFABA9A3)   // lighter so it's legible on the new bar

@Composable
fun HomeScreen(
    navController: NavController,
    plantViewModel: PlantViewModel
) {
    val plants by plantViewModel.plants.collectAsState(initial = emptyList())

    // Sort state: false = A→Z, true = Z→A (swap for your own sort logic)
    var sortAscending by remember { mutableStateOf(true) }
    val sortedPlants = if (sortAscending) plants.sortedBy { it.name }
    else plants.sortedByDescending { it.name }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPage)
            .padding(top = 36.dp)   // more breathing room at top
    ) {
        TopBar(onSearchClick = { navController.navigate("search") })

        Spacer(modifier = Modifier.height(16.dp))

        // Section label row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "YOUR PLANTS (${plants.size})",
                color = TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp
            )
            Text(
                text = if (sortAscending) "Sort A→Z ↕" else "Sort Z→A ↕",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { sortAscending = !sortAscending }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            items(sortedPlants) { plant ->
                PlantCard(
                    imageUrl = plant.imageUrl,
                    name = plant.name,
                    statusColor = getStatusColor(plant.status),
                    onInfoClick = { navController.navigate("plant/${plant.id}/care") }
                )
            }
        }

        BottomActions(navController)
    }
}

@Composable
fun TopBar(onSearchClick: () -> Unit) {
    val dateLabel = try {
        LocalDate.now().format(
            DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
        )
    } catch (e: Exception) { "" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = dateLabel.uppercase(),
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.2.sp
            )
            Text(
                text = "My Garden",
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
        }

        Box(
            modifier = Modifier
                .size(42.dp)
                .background(BgNavBar, CircleShape)
                .clickable { onSearchClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = BgPage,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun PlantCard(
    imageUrl: String?,
    name: String,
    statusColor: Color,
    onInfoClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(115.dp)
            .shadow(3.dp, RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = imageUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.alocasia),
                error = painterResource(R.drawable.alocasia),
                fallback = painterResource(R.drawable.alocasia),
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(2.dp, Color(0xFFDCEFD8), RoundedCornerShape(18.dp))
            )

            Spacer(modifier = Modifier.width(15.dp))

            Text(
                text = name.split(" ").joinToString(" ") { word ->
                    word.replaceFirstChar { it.uppercase() }
                },
                modifier = Modifier.weight(1f),
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 26.sp
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(statusColor, CircleShape)
                )
//                Spacer(modifier = Modifier.width(5.dp))
                IconButton(onClick = onInfoClick) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Plant information",
                        tint = BgNavBar,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BottomActions(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .background(BgNavBar, RoundedCornerShape(22.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        NavBarButton(
            icon = Icons.Default.Add,
            label = "ADD PLANT",
            active = true,
            modifier = Modifier.weight(1f),
            onClick = { navController.navigate("add_plant") }
        )
        NavBarButton(
            icon = Icons.Default.ShoppingCart,
            label = "STORE ASSISTANT",
            active = false,
            modifier = Modifier.weight(1f),
            onClick = { navController.navigate("store_assistant") }
        )
        NavBarButton(
            icon = Icons.Default.Settings,
            label = "SETTINGS",
            active = false,
            modifier = Modifier.weight(1f),
            onClick = { navController.navigate("settings") }
        )
    }
}

@Composable
fun NavBarButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor    = if (active) BgNavActive else Color.Transparent
    val iconColor  = if (active) TextNavActive else TextNavIdle
    val labelColor = if (active) TextNavActive else TextNavIdle

    Column(
        modifier = modifier
            .background(bgColor, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(24.dp)   // was 20.dp
        )
        Text(
            text = label,
            color = labelColor,
            fontSize = 10.sp,                  // was 9.sp
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp
        )
    }
}

fun getStatusColor(status: String): Color {
    return when (status) {
        "warning" -> Color(0xFFFFD43B)
        "ok"      -> Color(0xFF9AC8A0)
        else      -> Color(0xFF9AC8A0)
    }
}