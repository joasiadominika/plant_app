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
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.example.plantmate.data.PlantCareTask

private val BgPage = Color(0xFFF7F5F0)
private val BgCard = Color.White
private val BgNavBar = Color(0xFF3B3830)
private val TextPrimary = Color(0xFF2C2A25)
private val TextMuted = Color(0xFF8C8880)
private val BorderCard = Color(0xFFE8E5DF)
private val TextNavIdle = Color(0xFFABA9A3)

enum class CareType {
    WATERING,
    FERTILIZING,
    REPOTTING,
    PRUNING
}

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
            .background(BgPage)
            .padding(top = 36.dp)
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
                .padding(horizontal = 20.dp)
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

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .align(Alignment.CenterHorizontally)
                    .background(statusColor, CircleShape)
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

        PlantInfoBottomBar(
            navController = navController,
            plantId = plantId
        )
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

@Composable
fun PlantInfoTopBar(
    navController: NavController,
    plantName: String,
    onDeleteClick: () -> Unit
) {
    val dateLabel = try {
        LocalDate.now().format(
            DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.getDefault())
        )
    } catch (e: Exception) { "" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dateLabel.uppercase(),
                color = TextMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.2.sp
            )

            Text(
                text = plantName.split(" ").joinToString(" ") { word ->
                    word.replaceFirstChar { it.uppercase() }
                },
                color = TextPrimary,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.5).sp
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(Color(0xFFF5D5CE), CircleShape)
                    .clickable { onDeleteClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete this plant",
                    tint = Color(0xFFC62828),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(BgNavBar, CircleShape)
                    .clickable { navController.navigate("home") },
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
fun PlantInfoBottomBar(
    navController: NavController,
    plantId: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .background(BgNavBar, RoundedCornerShape(22.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        InfoNavBarButton(
            icon = Icons.Default.Warning,
            label = "HEALTH ASSISTANT",
            active = false,
            modifier = Modifier.weight(1f),
            onClick = { navController.navigate("health_assistant?returnPlantId=$plantId") }
        )

        InfoNavBarButton(
            icon = Icons.Default.ShoppingCart,
            label = "STORE ASSISTANT",
            active = false,
            modifier = Modifier.weight(1f),
            onClick = { navController.navigate("store_assistant?returnPlantId=$plantId") }
        )
    }
}

@Composable
fun InfoNavBarButton(
    icon: ImageVector,
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val bgColor = if (active) Color(0xFF4A6741) else Color.Transparent
    val iconColor = if (active) Color(0xFFA8C8A0) else TextNavIdle
    val labelColor = iconColor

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
            modifier = Modifier.size(24.dp)
        )

        Text(
            text = label,
            color = labelColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp
        )
    }
}

@Composable
fun PlantCareContent(
    plantId: Int,
    statusColor: Color,
    plantViewModel: PlantViewModel
) {
    val plants by plantViewModel.plants.collectAsState(initial = emptyList())
    val plant = plants.find { it.id == plantId }

    val tasks by plantViewModel
        .getTasksForPlant(plantId)
        .collectAsState(initial = emptyList())

    val careTasks by plantViewModel
        .getCareTasksForPlant(plantId)
        .collectAsState(initial = emptyList())

    var newTask by remember { mutableStateOf("") }

    if (plant == null) {
        Text("Plant not found")
        return
    }

    careTasks.forEach { task ->
        CareActionCard(
            task = task,
            onDone = {
                plantViewModel.markCareTaskDone(task)
            }
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Text(
        text = "MY TASKS:",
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
            label = { Text("Add your own task") },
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

    Spacer(modifier = Modifier.height(12.dp))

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
                fontSize = 17.sp,
                textDecoration = if (task.isDone) {
                    TextDecoration.LineThrough
                } else {
                    TextDecoration.None
                }
            )

            if (task.isDone) {
                IconButton(onClick = { plantViewModel.deleteTask(task) }) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete task",
                        tint = Color(0xFFB00020)
                    )
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(28.dp))

    Text(
        text = "CARE REMINDERS:",
        color = Color(0xFF1F3D24),
        fontSize = 20.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp
    )

    Spacer(modifier = Modifier.height(12.dp))

    if (plant.careInstructions == null) {
        Text(
            text = "No care instructions found for this plant.",
            color = Color(0xFF9A5B2F),
            fontSize = 14.sp
        )
    }

    plant.careInstructions?.watering?.let {
        CareInstructionCard(
            title = "Water",
            icon = Icons.Default.WaterDrop,
            instruction = it.instruction,
            trigger = it.trigger,
            frequency = it.frequency_label,
            caution = it.caution
        )
    }

    plant.careInstructions?.pruning?.let {
        CareInstructionCard(
            title = "Prune",
            icon = Icons.Default.ContentCut,
            instruction = it.instruction,
            trigger = it.trigger,
            frequency = it.frequency_label,
            caution = it.caution
        )
    }

    plant.careInstructions?.fertilizing?.let {
        if (it.source_section != null) {
            CareInstructionCard(
                title = "Fertilize",
                icon = Icons.Default.Spa,
                instruction = it.instruction,
                trigger = it.trigger,
                frequency = it.frequency_label,
                caution = it.caution
            )
        }
    }

    plant.careInstructions?.repotting?.let {
        if (it.source_section != null) {
            CareInstructionCard(
                title = "Repot",
                icon = Icons.Default.Home,
                instruction = it.instruction,
                trigger = it.trigger,
                frequency = it.frequency_label,
                caution = it.caution
            )
        }
    }

}

@Composable
fun CareActionCard(
    task: PlantCareTask,
    onDone: () -> Unit
) {
    val today = LocalDate.now()

    val lastDone = task.lastDoneDate
        ?.let { LocalDate.parse(it) }
        ?: today

    val nextDate = lastDone.plusDays(task.intervalDays.toLong())
    val daysLeft = java.time.temporal.ChronoUnit.DAYS.between(today, nextDate)

    val timeText = when {
        daysLeft <= 0 -> "Today"
        daysLeft == 1L -> "1 day"
        else -> "$daysLeft days"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when (task.careType) {
                    "watering" -> Icons.Default.WaterDrop
                    "pruning" -> Icons.Default.ContentCut
                    else -> Icons.Default.Spa
                },
                contentDescription = null,
                tint = Color(0xFF2F7D46),
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    color = Color(0xFF1F3D24),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Time: $timeText",
                    color = Color(0xFF2F7D46),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )

                if (!task.instruction.isNullOrBlank()) {
                    Text(
                        text = task.instruction,
                        color = Color(0xFF6A7566),
                        fontSize = 13.sp
                    )
                }
            }

            Button(
                onClick = onDone,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1F3D24),
                    contentColor = Color.White
                )
            ) {
                Text("Done")
            }
        }
    }
}

@Composable
fun CareInstructionCard(
    title: String,
    icon: ImageVector,
    instruction: String?,
    trigger: String?,
    frequency: String?,
    caution: String?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color(0xFF2F7D46),
                modifier = Modifier.size(30.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = Color(0xFF1F3D24),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                if (!instruction.isNullOrBlank()) {
                    Text(
                        text = instruction,
                        color = Color(0xFF1F3D24),
                        fontSize = 15.sp,
                        lineHeight = 20.sp
                    )
                }

                if (!trigger.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = trigger,
                        color = Color(0xFF6A7566),
                        fontSize = 14.sp,
                        lineHeight = 19.sp
                    )
                }

                if (!frequency.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = frequency,
                        color = Color(0xFF2F7D46),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (!caution.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = caution,
                        color = Color(0xFF9A5B2F),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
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
        text = plantName.split(" ").joinToString(" ") { word ->
            word.replaceFirstChar { it.uppercase() }
        },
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