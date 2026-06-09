package com.example.plantmate.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.plantmate.R
import com.example.plantmate.viewmodel.PlantViewModel
import androidx.compose.runtime.getValue
import androidx.compose.material3.*
import androidx.compose.ui.text.style.TextDecoration
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import com.example.plantmate.data.getSunIconFromText
import com.example.plantmate.data.getWaterIconFromText
import androidx.compose.ui.draw.clip

@Composable
fun PlantInfoScreen(
    navController: NavController,
    plantViewModel: PlantViewModel,
    plantId: Int,
    selectedTab: String,
) {
    val plants by plantViewModel.plants.collectAsState(initial = emptyList())
    val plant = plants.find { it.id == plantId }
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (plant == null) {
        Text("Plant not found")
        return
    }

    val plantName = plant.name
    val plantImageUrl = plant.imageUrl
    val statusColor = getStatusColor(plant.status)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFDF8))
            .padding(20.dp)
    ) {
        PlantInfoTopBar(
            navController = navController,
            plantName = plantName,
            onDeleteClick = {
                showDeleteDialog = true
            }
        )

        Spacer(modifier = Modifier.height(18.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                TabButton(
                    text = "DETAILS",
                    selected = selectedTab == "details",
                    onClick = { navController.navigate("plant/$plantId/details") }
                )

                TabButton(
                    text = "CARE",
                    selected = selectedTab == "care",
                    onClick = { navController.navigate("plant/$plantId/care") }
                )
            }

            Spacer(modifier = Modifier.height(22.dp))

            AsyncImage(
                model = plantImageUrl,
                contentDescription = plantName,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.alocasia),
                error = painterResource(R.drawable.alocasia),
                fallback = painterResource(R.drawable.alocasia),
                modifier = Modifier
                    .size(110.dp)
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(28.dp))
                    .border(3.dp, Color(0xFFDCEFD8), RoundedCornerShape(28.dp))
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedTab == "details") {
                PlantQuickInfoRow(
                    sunlightText = plant.sunlightInfo ?: plant.description,
                    wateringText = plant.wateringInfo ?: plant.description
                )

                Spacer(modifier = Modifier.height(18.dp))

                PlantDetailsContent(
                    plantName = plant.name,
                    scientificName = plant.scientificName,
                    description = plant.description,
                    pruning = plant.pruning,
                    sunlightInfo = plant.sunlightInfo,
                    wateringInfo = plant.wateringInfo
                )
            } else {
                PlantCareContent(
                    plantId = plantId,
                    statusColor = statusColor,
                    plantViewModel = plantViewModel
                )
            }
        }

        PlantInfoBottomBar(navController)
    }
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color(0xFFFDFDF8),
            shape = RoundedCornerShape(28.dp),
            icon = {
                Image(
                    painter = painterResource(R.drawable.leaf),
                    contentDescription = "Sad plant",
                    modifier = Modifier.size(72.dp)
                )
            },
            title = {
                Text(
                    text = "Delete this plant?",
                    color = Color(0xFF1F3D24),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete $plantName? This action cannot be undone.",
                    color = Color(0xFF4F5F4A),
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        plantViewModel.deletePlant(plant)
                        showDeleteDialog = false
                        navController.navigate("home") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB00020),
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteDialog = false },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = "Cancel",
                        color = Color(0xFF1F3D24)
                    )
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlantInfoTopBar(
    navController: NavController,
    plantName: String,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { navController.navigate("settings") }) {
            Icon(
                imageVector = Icons.Default.Settings,
                contentDescription = "Settings",
                tint = Color(0xFF1F3D24),
                modifier = Modifier.size(34.dp)
            )
        }

        Text(
            text = plantName.uppercase(),
            modifier = Modifier.weight(1f),
            color = Color(0xFF1F3D24),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp
        )

        IconButton(onClick = onDeleteClick) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete this plant",
                tint = Color(0xFFB00020),
                modifier = Modifier.size(32.dp)
            )
        }

        IconButton(onClick = { navController.navigate("home") }) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Home",
                tint = Color(0xFF2F7D46),
                modifier = Modifier.size(38.dp)
            )
        }
    }
}

@Composable
fun TabButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clickable { onClick() }
            .background(
                color = if (selected) Color(0xFFDCEFD8) else Color.Transparent,
                shape = RoundedCornerShape(50)
            )
            .border(
                width = 1.dp,
                color = Color(0xFF1F3D24),
                shape = RoundedCornerShape(50)
            )
            .padding(horizontal = 28.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = Color(0xFF1F3D24),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun PlantInfoBottomBar(navController: NavController) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        SmallBottomButton(
            icon = Icons.Default.Add,
            label = "ADD PLANT",
            onClick = { navController.navigate("add_plant") }
        )

        SmallBottomButton(
            icon = Icons.Default.Warning,
            label = "HEALTH ASSISTANT",
            onClick = { navController.navigate("health_assistant") }
        )

        SmallBottomButton(
            icon = Icons.Default.ShoppingCart,
            label = "STORE ASSISTANT",
            onClick = { navController.navigate("store_assistant") }
        )
    }
}

@Composable
fun SmallBottomButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .background(Color(0xFFF1F6EA), RoundedCornerShape(8.dp))
                .border(1.dp, Color(0xFFD5DDCC), RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color(0xFF1F3D24),
                modifier = Modifier.size(34.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            color = Color(0xFF1F3D24),
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 12.sp
        )
    }
}

@Composable
fun PlantCareContent(
    plantId: Int,
    statusColor: Color,
    plantViewModel: PlantViewModel
) {
    val tasks by plantViewModel
        .getTasksForPlant(plantId)
        .collectAsState(initial = emptyList())

    var newTask by remember { mutableStateOf("") }

    Box(
        modifier = Modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(statusColor, CircleShape)
        )
    }

    Spacer(modifier = Modifier.height(28.dp))

    Text(
        text = "TO DO:",
        color = Color(0xFF1F3D24),
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp
    )

    Spacer(modifier = Modifier.height(12.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = newTask,
            onValueChange = { newTask = it },
            label = { Text("New task") },
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        IconButton(
            onClick = {
                if (newTask.isNotBlank()) {
                    plantViewModel.addTask(plantId, newTask)
                    newTask = ""
                }
            }
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add task",
                tint = Color(0xFF1F3D24)
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    tasks.forEach { task ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = task.isDone,
                onCheckedChange = { checked ->
                    plantViewModel.setTaskDone(task, checked)
                }
            )

            Text(
                text = task.title,
                modifier = Modifier.weight(1f),
                color = Color(0xFF1F3D24),
                fontSize = 18.sp,
                textDecoration = if (task.isDone) {
                    TextDecoration.LineThrough
                } else {
                    TextDecoration.None
                }
            )

            if (task.isDone) {
                IconButton(
                    onClick = {
                        plantViewModel.deleteTask(task)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete task",
                        tint = Color(0xFFB00020)
                    )
                }
            }
        }
    }
}

@Composable
fun PlantDetailsContent(
    plantName: String,
    scientificName: String?,
    description: String?,
    pruning: String?,
    sunlightInfo: String?,
    wateringInfo: String?
) {
    Text(
        text = "ABOUT:",
        color = Color(0xFF1F3D24),
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp
    )

    Spacer(modifier = Modifier.height(14.dp))

    Text(
        text = plantName,
        color = Color(0xFF1F3D24),
        fontSize = 22.sp,
        fontWeight = FontWeight.Bold
    )

    if (!scientificName.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = scientificName,
            color = Color(0xFF6A7566),
            fontSize = 16.sp,
            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    Text(
        text = description ?: "No description available.",
        color = Color(0xFF1F3D24),
        fontSize = 17.sp,
        lineHeight = 24.sp
    )

    Spacer(modifier = Modifier.height(24.dp))

    CareInfoBlock("PRUNING", pruning, Icons.Default.ContentCut)
    CareInfoBlock("SUNLIGHT", sunlightInfo, getSunIconFromText(sunlightInfo))
    CareInfoBlock("WATERING", wateringInfo, getWaterIconFromText(wateringInfo))

    Spacer(modifier = Modifier.height(24.dp))
}

@Composable
fun CareInfoBlock(
    title: String,
    text: String?,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    if (text.isNullOrBlank()) return

    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color(0xFF2F7D46),
                    modifier = Modifier.size(26.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = title,
                    modifier = Modifier.weight(1f),
                    color = Color(0xFF1F3D24),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )

                Icon(
                    imageVector = if (expanded) {
                        Icons.Default.KeyboardArrowUp
                    } else {
                        Icons.Default.KeyboardArrowDown
                    },
                    contentDescription = null,
                    tint = Color(0xFF1F3D24)
                )
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = text,
                    color = Color(0xFF1F3D24),
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                )
            }
        }
    }
}

@Composable
fun PlantQuickInfoRow(
    sunlightText: String?,
    wateringText: String?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        QuickInfoItem(
            icon = getSunIconFromText(sunlightText),
            label = "Light"
        )

        QuickInfoItem(
            icon = getWaterIconFromText(wateringText),
            label = "Water"
        )
    }
}

@Composable
fun QuickInfoItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color(0xFF2F7D46),
            modifier = Modifier.size(34.dp)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = label,
            color = Color(0xFF1F3D24),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}