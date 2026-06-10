package com.example.plantmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.plantmate.viewmodel.PlantViewModel
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.clickable
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val BgPage = Color(0xFFF7F5F0)
private val BgNavBar = Color(0xFF3B3830)
private val TextPrimary = Color(0xFF2C2A25)
private val TextMuted = Color(0xFF8C8880)

@Composable
fun SettingsScreen(
    navController: NavController,
    plantViewModel: PlantViewModel
) {
    val savedSettings by plantViewModel.roomSettings.collectAsState(initial = null)

    var sunlight by remember { mutableStateOf("Medium") }
    var humidity by remember { mutableStateOf("Medium") }
    var temperature by remember { mutableStateOf("Medium") }

    LaunchedEffect(savedSettings) {
        savedSettings?.let {
            sunlight = it.sunlight
            humidity = it.humidity
            temperature = it.temperature
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPage)
            .padding(top = 36.dp),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            bottom = 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SettingsTopBar(
                onHomeClick = { navController.navigate("home") }
            )
        }

        item {
            Text(
                text = "YOUR ROOM",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.5.sp
            )

            Text(
                text = "saved room conditions",
                color = TextMuted,
                fontSize = 13.sp
            )
        }

        item {
            ConditionSelectorCard(
                icon = Icons.Default.WbSunny,
                title = "Sunlight",
                subtitle = "How much natural light reaches your room",
                options = listOf("Low", "Medium", "High"),
                selected = sunlight,
                onSelected = { sunlight = it },
                iconBackground = Color(0xFFFFF3D8),
                iconColor = Color(0xFFE0A800)
            )
        }

        item {
            ConditionSelectorCard(
                icon = Icons.Default.WaterDrop,
                title = "Humidity",
                subtitle = "How humid or dry your room is",
                options = listOf("Low", "Medium", "High"),
                selected = humidity,
                onSelected = { humidity = it },
                iconBackground = Color(0xFFE7F3FA),
                iconColor = Color(0xFF4A8FB8)
            )
        }

        item {
            ConditionSelectorCard(
                icon = Icons.Default.DeviceThermostat,
                title = "Temperature",
                subtitle = "The usual temperature in your room",
                options = listOf("Cool", "Medium", "Warm"),
                selected = temperature,
                onSelected = { temperature = it },
                iconBackground = Color(0xFFFFE8DF),
                iconColor = Color(0xFFD87A5C)
            )
        }

        item {
            Button(
                onClick = {
                    plantViewModel.saveRoomSettings(
                        sunlight = sunlight,
                        humidity = humidity,
                        temperature = temperature
                    )
                    navController.navigate("home")
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BgNavBar,
                    contentColor = BgPage
                )
            ) {
                Text(
                    text = "SAVE ROOM SETTINGS",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun SettingsTopBar(
    onHomeClick: () -> Unit
) {
    val dateLabel = try {
        LocalDate.now().format(
            DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
        )
    } catch (e: Exception) { "" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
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
                text = "Settings",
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
                .clickable { onHomeClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Home",
                tint = BgPage,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}