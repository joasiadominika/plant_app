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
            .background(Color(0xFFFDFDF8))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = Color(0xFF1F3D24),
                    modifier = Modifier.size(34.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "SETTINGS",
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF1F3D24),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                IconButton(onClick = { navController.navigate("home") }) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = "Home",
                        tint = Color(0xFF2F7D46),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }
        }

        item {
            Text(
                text = "YOUR ROOM",
                color = Color(0xFF1F3D24),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            Text(
                text = "saved room conditions",
                color = Color(0xFF5F665C),
                fontSize = 16.sp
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
                    containerColor = Color(0xFF2F7D46),
                    contentColor = Color.White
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