package com.example.plantmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.ui.draw.shadow
import com.example.plantmate.viewmodel.PlantViewModel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.foundation.layout.BoxWithConstraints

data class CatalogPlant(
    val name: String,
    val sunlight: String,
    val humidity: String,
    val temperature: String,
    val difficulty: String
)

val catalogPlants = listOf(
    CatalogPlant("Snake Plant", "Low", "Low", "Medium", "Easy"),
    CatalogPlant("Pothos", "Medium", "Medium", "Medium", "Easy"),
    CatalogPlant("Aloe Vera", "High", "Low", "Warm", "Easy"),
    CatalogPlant("Alocasia", "Medium", "High", "Warm", "Medium"),
    CatalogPlant("Calathea", "Medium", "High", "Warm", "Hard"),
    CatalogPlant("Rubber Plant", "Medium", "Medium", "Medium", "Easy")
)

@Composable
fun StoreAssistantScreen(
    navController: NavController,
    plantViewModel: PlantViewModel
) {
    val savedSettings by plantViewModel.roomSettings.collectAsState(initial = null)

    var sunlight by remember { mutableStateOf("Medium") }
    var humidity by remember { mutableStateOf("Medium") }
    var temperature by remember { mutableStateOf("Medium") }

    var customRoomSettings by remember { mutableStateOf(false) }

    LaunchedEffect(savedSettings) {
        if (!customRoomSettings) {
            sunlight = savedSettings?.sunlight ?: "Medium"
            humidity = savedSettings?.humidity ?: "Medium"
            temperature = savedSettings?.temperature ?: "Medium"
        }
    }

    var selectedPlant by remember { mutableStateOf(catalogPlants.first().name) }

    var mode by remember { mutableStateOf<String?>(null) }

    val selectedCatalogPlant = catalogPlants.first { it.name == selectedPlant }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFDF8))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            StoreAssistantTopBar(navController)
        }

        item {
            RoomConditionsSection(
                customRoomSettings = customRoomSettings,
                onToggleCustomSettings = {
                    customRoomSettings = !customRoomSettings

                    if (!customRoomSettings) {
                        sunlight = savedSettings?.sunlight ?: "Medium"
                        humidity = savedSettings?.humidity ?: "Medium"
                        temperature = savedSettings?.temperature ?: "Medium"
                    }
                },
                sunlight = sunlight,
                humidity = humidity,
                temperature = temperature,
                onSunlightSelected = { sunlight = it },
                onHumiditySelected = { humidity = it },
                onTemperatureSelected = { temperature = it }
            )
        }

        item {
            AssistantActionCard(
                icon = Icons.Default.CheckCircle,
                title = "Check Plant Compatibility",
                description = "See whether a plant matches your room conditions.",
                backgroundColor = Color(0xFFEAF7E7),
                onClick = { mode = "compatibility" }
            )

            Spacer(modifier = Modifier.height(14.dp))

            AssistantActionCard(
                icon = Icons.Default.AutoAwesome,
                title = "Recommended Plants",
                description = "Discover plants suitable for your environment.",
                backgroundColor = Color(0xFFF3F8E6),
                onClick = { mode = "recommendations" }
            )
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }

        when (mode) {
            "compatibility" -> {
                item {
                    CompatibilitySection(
                        selectedPlant = selectedPlant,
                        onPlantSelected = { selectedPlant = it },
                        plant = selectedCatalogPlant,
                        sunlight = sunlight,
                        humidity = humidity,
                        temperature = temperature
                    )
                }
            }

            "recommendations" -> {
                val groupedPlants = catalogPlants
                    .map { plant ->
                        plant to compatibilityScore(plant, sunlight, humidity, temperature)
                    }
                    .groupBy { (_, score) ->
                        when (score) {
                            3 -> "PERFECT MATCH"
                            2 -> "GOOD MATCH"
                            else -> "RISKY CHOICE"
                        }
                    }

                RecommendationGroup(
                    title = "PERFECT MATCH",
                    plants = groupedPlants["PERFECT MATCH"].orEmpty()
                )

                RecommendationGroup(
                    title = "GOOD MATCH",
                    plants = groupedPlants["GOOD MATCH"].orEmpty()
                )

                RecommendationGroup(
                    title = "RISKY CHOICE",
                    plants = groupedPlants["RISKY CHOICE"].orEmpty()
                )
            }
        }
    }
}

@Composable
fun StoreAssistantTopBar(navController: NavController) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.ShoppingCart,
            contentDescription = null,
            tint = Color(0xFF1F3D24),
            modifier = Modifier.size(34.dp)
        )

        Text(
            text = "STORE ASSISTANT",
            modifier = Modifier.weight(1f),
            color = Color(0xFF1F3D24),
            fontSize = 22.sp,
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



@Composable
fun RoomConditionsSection(
    customRoomSettings: Boolean,
    onToggleCustomSettings: () -> Unit,
    sunlight: String,
    humidity: String,
    temperature: String,
    onSunlightSelected: (String) -> Unit,
    onHumiditySelected: (String) -> Unit,
    onTemperatureSelected: (String) -> Unit
) {
    Text(
        text = if (customRoomSettings) "ROOM CONDITIONS" else "YOUR ROOM CONDITIONS",
        color = Color(0xFF1F3D24),
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp
    )

    Text(
        text = if (customRoomSettings) "for this search" else "saved room settings",
        color = Color(0xFF5F665C),
        fontSize = 16.sp
    )

    Spacer(modifier = Modifier.height(14.dp))

    RoomSettingsButton(
        text = if (customRoomSettings) "USE MY ROOM SETTINGS" else "CHANGE SETTINGS FOR THIS SEARCH",
        subtitle = if (customRoomSettings) "Apply your saved room conditions" else "Adjust conditions only for this search",
        onClick = onToggleCustomSettings
    )

    if (customRoomSettings) {
        Spacer(modifier = Modifier.height(18.dp))

        ConditionSelectorCard(
            icon = Icons.Default.WbSunny,
            title = "Sunlight",
            subtitle = "How much natural light reaches your room",
            options = listOf("Low", "Medium", "High"),
            selected = sunlight,
            onSelected = onSunlightSelected,
            iconBackground = Color(0xFFFFF3D8),
            iconColor = Color(0xFFE0A800)
        )

        ConditionSelectorCard(
            icon = Icons.Default.WaterDrop,
            title = "Humidity",
            subtitle = "How humid or dry your room is",
            options = listOf("Low", "Medium", "High"),
            selected = humidity,
            onSelected = onHumiditySelected,
            iconBackground = Color(0xFFE7F3FA),
            iconColor = Color(0xFF4A8FB8)
        )

        ConditionSelectorCard(
            icon = Icons.Default.DeviceThermostat,
            title = "Temperature",
            subtitle = "The usual temperature in your room",
            options = listOf("Cool", "Medium", "Warm"),
            selected = temperature,
            onSelected = onTemperatureSelected,
            iconBackground = Color(0xFFFFE8DF),
            iconColor = Color(0xFFD87A5C)
        )
    }
}

@Composable
fun RoomSettingsButton(
    text: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF4FBF3)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = null,
                tint = Color(0xFF2F7D46),
                modifier = Modifier.size(34.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = text,
                    color = Color(0xFF1F3D24),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = subtitle,
                    color = Color(0xFF5F665C),
                    fontSize = 13.sp
                )
            }

            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFF2F7D46)
            )
        }
    }
}

@Composable
fun ConditionSelectorCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit,
    iconBackground: Color,
    iconColor: Color
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFDF9)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier.padding(16.dp)
        ) {
            val compact = maxWidth < 360.dp

            if (compact) {
                Column {
                    ConditionInfo(icon, title, subtitle, iconBackground, iconColor)

                    Spacer(modifier = Modifier.height(14.dp))

                    GreenChipRow(options, selected, onSelected)
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ConditionInfo(
                        icon = icon,
                        title = title,
                        subtitle = subtitle,
                        iconBackground = iconBackground,
                        iconColor = iconColor,
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    GreenChipRow(options, selected, onSelected)
                }
            }
        }
    }
}

@Composable
fun ConditionInfo(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconBackground: Color,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .background(iconBackground, RoundedCornerShape(50)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(30.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = title,
                color = Color(0xFF1F3D24),
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                color = Color(0xFF5F665C),
                fontSize = 13.sp,
                lineHeight = 17.sp
            )
        }
    }
}

@Composable
fun GreenChipRow(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { option ->
            FilterChip(
                selected = selected == option,
                onClick = { onSelected(option) },
                label = {
                    Text(
                        text = option,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFDDEEDC),
                    selectedLabelColor = Color(0xFF1F3D24),
                    containerColor = Color.White,
                    labelColor = Color(0xFF1F3D24)
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selected == option,
                    borderColor = Color(0xFFC8D3C4),
                    selectedBorderColor = Color(0xFF9AC8A0)
                )
            )
        }
    }
}

@Composable
fun CompatibilitySection(
    selectedPlant: String,
    onPlantSelected: (String) -> Unit,
    plant: CatalogPlant,
    sunlight: String,
    humidity: String,
    temperature: String
) {
    Text(
        text = "CHOOSE PLANT",
        color = Color(0xFF1F3D24),
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold
    )

    Spacer(modifier = Modifier.height(10.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        catalogPlants.take(3).forEach { catalogPlant ->
            FilterChip(
                selected = selectedPlant == catalogPlant.name,
                onClick = { onPlantSelected(catalogPlant.name) },
                label = { Text(catalogPlant.name) }
            )
        }
    }

    Spacer(modifier = Modifier.height(18.dp))

    val score = compatibilityScore(plant, sunlight, humidity, temperature)

    CompatibilityResultCard(
        plant = plant,
        score = score,
        result = when (score) {
            3 -> "Great match"
            2 -> "Medium match"
            1 -> "Weak match"
            else -> "Not recommended"
        },
        description = compatibilityDescription(score),
        sunlight = sunlight,
        humidity = humidity,
        temperature = temperature
    )
}

@Composable
fun CompatibilityResultCard(
    plant: CatalogPlant,
    score: Int,
    result: String,
    description: String,
    sunlight: String,
    humidity: String,
    temperature: String
) {
    val cardColor = when (score) {
        3 -> Color(0xFFF0F8EE)
        2 -> Color(0xFFFFF8D8)
        else -> Color(0xFFFFEFEC)
    }

    val badgeColor = when (score) {
        3 -> Color(0xFF9AC8A0)
        2 -> Color(0xFFFFD43B)
        else -> Color(0xFFE89A8A)
    }

    val resultColor = when (score) {
        3 -> Color(0xFF2F7D46)   // green - Great match
        2 -> Color(0xFFE0A800)   // yellow - Medium match
        else -> Color(0xFFC62828) // red - Weak match / Not recommended
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(22.dp))
            .background(cardColor, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = plant.name,
                    color = Color(0xFF1F3D24),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = result.uppercase(),
                    color = resultColor,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }

            Box(
                modifier = Modifier
                    .background(badgeColor, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$score/3",
                    color = Color(0xFF1F3D24),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = description,
            color = Color(0xFF6A7566),
            fontSize = 14.sp,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        SoftDivider()

        ConditionLine(
            icon = Icons.Default.WbSunny,
            label = "Sunlight",
            roomValue = sunlight,
            plantValue = plant.sunlight
        )

        SoftDivider()

        ConditionLine(
            icon = Icons.Default.WaterDrop,
            label = "Humidity",
            roomValue = humidity,
            plantValue = plant.humidity
        )

        SoftDivider()

        ConditionLine(
            icon = Icons.Default.DeviceThermostat,
            label = "Temperature",
            roomValue = temperature,
            plantValue = plant.temperature
        )
    }
}

@Composable
fun ConditionLine(
    icon: ImageVector,
    label: String,
    roomValue: String,
    plantValue: String
) {
    val isOk = roomValue == plantValue
    val accentColor = if (isOk) Color(0xFF2F7D46) else Color(0xFFC62828)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor.copy(alpha = 0.75f),
            modifier = Modifier.size(36.dp)
        )

        Spacer(modifier = Modifier.width(22.dp))

        Column {
            Text(
                text = label,
                color = accentColor,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = if (isOk)
                    "good match ($roomValue)"
                else
                    "needs $plantValue • your room has $roomValue",
                color = Color(0xFF5F665C),
                fontSize = 15.sp,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun SoftDivider() {
    Divider(
        color = Color(0xFFDDE4D8),
        thickness = 1.dp
    )
}

fun compatibilityScore(
    plant: CatalogPlant,
    sunlight: String,
    humidity: String,
    temperature: String
): Int {
    var score = 0

    if (plant.sunlight == sunlight) score++
    if (plant.humidity == humidity) score++
    if (plant.temperature == temperature) score++

    return score
}

fun compatibilityDescription(score: Int): String {
    return when (score) {
        3 -> "This plant should thrive in your room conditions."
        2 -> "This plant can work, but one condition may need adjustment."
        1 -> "This plant may struggle in your room."
        else -> "This plant does not match your current room conditions."
    }
}

fun LazyListScope.RecommendationGroup(
    title: String,
    plants: List<Pair<CatalogPlant, Int>>
) {
    val description = when (title) {
        "PERFECT MATCH" -> "These plants should thrive in your room conditions."
        "GOOD MATCH" -> "These plants can work, but one condition may need adjustment."
        else -> "These plants may struggle in your current conditions."
    }
    val headerColor = when (title) {
        "PERFECT MATCH" -> Color(0xFF9AC8A0)
        "GOOD MATCH" -> Color(0xFFFFD43B)
        else -> Color(0xFFE89A8A)
    }

    val cardColor = when (title) {
        "PERFECT MATCH" -> Color(0xFFF0F8EE)
        "GOOD MATCH" -> Color(0xFFFFF8D8)
        else -> Color(0xFFFFEFEC)
    }

    if (plants.isNotEmpty()) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(22.dp))
                    .background(headerColor, RoundedCornerShape(18.dp))
                    .padding(horizontal = 18.dp, vertical = 12.dp)
            ) {
                Text(
                    text = title,
                    color = Color(0xFF1F3D24),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = description,
                color = Color(0xFF6A7566),
                fontSize = 14.sp,
                lineHeight = 19.sp
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        items(plants) { (plant, score) ->
            RecommendationCard(
                plant = plant,
                score = score,
                cardColor = cardColor
            )
        }

        item {
            Spacer(modifier = Modifier.height(15.dp))
        }
    }
}

@Composable
fun RecommendationCard(
    plant: CatalogPlant,
    score: Int,
    cardColor: Color
) {
    val badgeColor = when (score) {
        3 -> Color(0xFF9AC8A0)
        2 -> Color(0xFFFFD43B)
        else -> Color(0xFFE89A8A)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(22.dp))
            .background(cardColor, RoundedCornerShape(22.dp))
            .padding(18.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = plant.name,
                modifier = Modifier.weight(1f),
                color = Color(0xFF1F3D24),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Box(
                modifier = Modifier
                    .background(badgeColor, RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$score/3",
                    color = Color(0xFF1F3D24),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Needs: ${plant.sunlight} sunlight • ${plant.humidity} humidity • ${plant.temperature} temperature",
            color = Color(0xFF6A7566),
            fontSize = 13.sp,
            lineHeight = 18.sp
        )
    }
}

@Composable
fun AssistantActionCard(
    icon: ImageVector,
    title: String,
    description: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color(0xFF1F3D24),
                modifier = Modifier.size(42.dp)
            )

            Spacer(modifier = Modifier.width(18.dp))

            Column {
                Text(
                    text = title,
                    color = Color(0xFF1F3D24),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = description,
                    color = Color(0xFF4F5F4A),
                    fontSize = 14.sp,
                    lineHeight = 19.sp
                )
            }
        }
    }
}
