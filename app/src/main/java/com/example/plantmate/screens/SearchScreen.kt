package com.example.plantmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.plantmate.R
import com.example.plantmate.viewmodel.PlantViewModel

// Same tokens as HomeScreen
private val BgPage      = Color(0xFFF7F5F0)
private val BgCard      = Color.White
private val BgNavBar    = Color(0xFF3B3830)
private val TextPrimary = Color(0xFF2C2A25)
private val TextMuted   = Color(0xFF8C8880)

@Composable
fun SearchScreen(
    navController: NavController,
    plantViewModel: PlantViewModel
) {
    val plants by plantViewModel.plants.collectAsState(initial = emptyList())
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    val filtered = remember(query, plants) {
        if (query.isBlank()) plants
        else plants.filter { it.name.contains(query, ignoreCase = true) }
    }

    // Auto-focus the search field when the screen opens
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPage)
            .padding(top = 36.dp)
    ) {
        // Search bar row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Back button
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(BgNavBar, CircleShape)
                    .clickable { navController.popBackStack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = BgPage,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Text input
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .background(BgCard, RoundedCornerShape(14.dp))
                    .border(1.dp, Color(0xFFE8E5DF), RoundedCornerShape(14.dp))
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = "Search plants…",
                        color = TextMuted,
                        fontSize = 15.sp
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    cursorBrush = SolidColor(TextPrimary),
                    textStyle = TextStyle(
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Result count
        Text(
            text = if (query.isBlank()) "ALL PLANTS (${plants.size})"
            else "RESULTS (${filtered.size})",
            color = TextMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.5.sp,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Results list — reuses PlantCard from HomeScreen
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No plants found for \"$query\"",
                    color = TextMuted,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filtered) { plant ->
                    PlantCard(
                        imageUrl = plant.imageUrl,
                        name = plant.name,
                        statusColor = getStatusColor(plant.status),
                        onInfoClick = {
                            navController.navigate("plant/${plant.id}/care")
                        }
                    )
                }
            }
        }
    }
}