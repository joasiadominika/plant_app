package com.example.plantmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.foundation.shape.CircleShape
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.material.icons.filled.ArrowBack

// Design tokens — same as HomeScreen
private val BgPage       = Color(0xFFF7F5F0)
private val BgCard       = Color.White
private val BgNavBar     = Color(0xFF3B3830)
private val BgNavActive  = Color(0xFF4A6741)
private val TextPrimary  = Color(0xFF2C2A25)
private val TextMuted    = Color(0xFF8C8880)
private val TextNavActive = Color(0xFFA8C8A0)
private val TextNavIdle  = Color(0xFFABA9A3)
private val BorderCard   = Color(0xFFE8E5DF)

data class CatalogPlant(
    val name: String,
    val sunlight: String,
    val humidity: String,
    val temperature: String,
    val difficulty: String
)

val catalogPlants = listOf(
    CatalogPlant("Snake Plant", "Low",    "Low",    "Medium", "Easy"),
    CatalogPlant("Pothos",      "Medium", "Medium", "Medium", "Easy"),
    CatalogPlant("Aloe Vera",   "High",   "Low",    "Warm",   "Easy"),
    CatalogPlant("Alocasia",    "Medium", "High",   "Warm",   "Medium"),
    CatalogPlant("Calathea",    "Medium", "High",   "Warm",   "Hard"),
    CatalogPlant("Rubber Plant","Medium", "Medium", "Medium", "Easy")
)

@Composable
fun StoreAssistantScreen(
    navController: NavController,
    plantViewModel: PlantViewModel,
    returnPlantId: Int? = null
) {
    val savedSettings by plantViewModel.roomSettings.collectAsState(initial = null)

    var sunlight    by remember { mutableStateOf("Medium") }
    var humidity    by remember { mutableStateOf("Medium") }
    var temperature by remember { mutableStateOf("Medium") }
    var customRoomSettings by remember { mutableStateOf(false) }

    LaunchedEffect(savedSettings) {
        if (!customRoomSettings) {
            sunlight    = savedSettings?.sunlight    ?: "Medium"
            humidity    = savedSettings?.humidity    ?: "Medium"
            temperature = savedSettings?.temperature ?: "Medium"
        }
    }

    var selectedPlant by remember { mutableStateOf(catalogPlants.first().name) }
    var mode by remember { mutableStateOf<String?>(null) }
    val selectedCatalogPlant = catalogPlants.first { it.name == selectedPlant }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgPage)
            .padding(top = 36.dp)
    ) {
        StoreAssistantTopBar(
            returnPlantId = returnPlantId,
            onBackClick = {
                if (returnPlantId != null) {
                    navController.navigate("plant/$returnPlantId/care")
                }
            },
            onHomeClick = { navController.navigate("home") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            item {
                RoomConditionsSection(
                    customRoomSettings = customRoomSettings,
                    onToggleCustomSettings = {
                        customRoomSettings = !customRoomSettings
                        if (!customRoomSettings) {
                            sunlight    = savedSettings?.sunlight    ?: "Medium"
                            humidity    = savedSettings?.humidity    ?: "Medium"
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
                    onClick = { mode = "compatibility" }
                )
            }

            item {
                AssistantActionCard(
                    icon = Icons.Default.AutoAwesome,
                    title = "Recommended Plants",
                    description = "Discover plants suitable for your environment.",
                    onClick = { mode = "recommendations" }
                )
            }

            item { Spacer(modifier = Modifier.height(4.dp)) }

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
                        .map { plant -> plant to compatibilityScore(plant, sunlight, humidity, temperature) }
                        .groupBy { (_, score) ->
                            when (score) {
                                3    -> "PERFECT MATCH"
                                2    -> "GOOD MATCH"
                                else -> "RISKY CHOICE"
                            }
                        }
                    RecommendationGroup("PERFECT MATCH", groupedPlants["PERFECT MATCH"].orEmpty())
                    RecommendationGroup("GOOD MATCH",    groupedPlants["GOOD MATCH"].orEmpty())
                    RecommendationGroup("RISKY CHOICE",  groupedPlants["RISKY CHOICE"].orEmpty())
                }
            }
        }
    }
}

@Composable
fun StoreAssistantTopBar(
    returnPlantId: Int?,
    onBackClick: () -> Unit,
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

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (returnPlantId != null) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(BgCard, CircleShape)
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back to plant",
                        tint = TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))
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
}

@Composable
fun BottomNav(navController: NavController) {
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
            active = false,
            modifier = Modifier.weight(1f),
            onClick = { navController.navigate("add_plant") }
        )
        NavBarButton(
            icon = Icons.Default.ShoppingCart,
            label = "STORE ASSISTANT",
            active = true,
            modifier = Modifier.weight(1f),
            onClick = { /* already here */ }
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
    // Toggle card
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleCustomSettings() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = TextPrimary),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Home,
                contentDescription = null,
                tint = TextNavActive,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (customRoomSettings) "USE MY ROOM SETTINGS" else "CHANGE SETTINGS FOR THIS SEARCH",
                    color = Color(0xFFF7F5F0),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = if (customRoomSettings) "Apply your saved room conditions" else "Adjust conditions only for this search",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = TextMuted
            )
        }
    }

    if (customRoomSettings) {
        Spacer(modifier = Modifier.height(10.dp))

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
            .padding(bottom = 10.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(BorderCard),
            width = 1.dp
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(iconBackground, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = title,    color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Text(text = subtitle, color = TextMuted,   fontSize = 12.sp, lineHeight = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { option ->
                    val isSelected = selected == option
                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) BgNavBar else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (isSelected) BgNavBar else BorderCard,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelected(option) }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = option,
                            color = if (isSelected) Color(0xFFF7F5F0) else TextMuted,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AssistantActionCard(
    icon: ImageVector,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = BgCard),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(BorderCard),
            width = 1.dp
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(BgPage, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = BgNavBar,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(text = title,       color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(text = description, color = TextMuted,   fontSize = 13.sp, lineHeight = 18.sp)
            }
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
    Text("CHOOSE PLANT", color = TextMuted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.5.sp)
    Spacer(modifier = Modifier.height(10.dp))

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        catalogPlants.take(3).forEach { catalogPlant ->
            val isSelected = selectedPlant == catalogPlant.name
            Box(
                modifier = Modifier
                    .background(if (isSelected) BgNavBar else BgCard, RoundedCornerShape(8.dp))
                    .border(1.dp, if (isSelected) BgNavBar else BorderCard, RoundedCornerShape(8.dp))
                    .clickable { onPlantSelected(catalogPlant.name) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = catalogPlant.name,
                    color = if (isSelected) Color(0xFFF7F5F0) else TextMuted,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))

    val score = compatibilityScore(plant, sunlight, humidity, temperature)
    CompatibilityResultCard(
        plant = plant, score = score,
        result = when (score) { 3 -> "Great match"; 2 -> "Medium match"; 1 -> "Weak match"; else -> "Not recommended" },
        description = compatibilityDescription(score),
        sunlight = sunlight, humidity = humidity, temperature = temperature
    )
}

@Composable
fun CompatibilityResultCard(
    plant: CatalogPlant, score: Int, result: String, description: String,
    sunlight: String, humidity: String, temperature: String
) {
    val cardColor = when (score) { 3 -> Color(0xFFF0F8EE); 2 -> Color(0xFFFFF8D8); else -> Color(0xFFFFEFEC) }
    val badgeColor = when (score) { 3 -> Color(0xFF9AC8A0); 2 -> Color(0xFFFFD43B); else -> Color(0xFFE89A8A) }
    val resultColor = when (score) { 3 -> Color(0xFF2F7D46); 2 -> Color(0xFFE0A800); else -> Color(0xFFC62828) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(18.dp))
            .background(cardColor, RoundedCornerShape(18.dp))
            .padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(plant.name, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(result.uppercase(), color = resultColor, fontSize = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            }
            Box(modifier = Modifier.background(badgeColor, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text("$score/3", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(description, color = TextMuted, fontSize = 13.sp, lineHeight = 18.sp)
        Spacer(modifier = Modifier.height(10.dp))
        SoftDivider()
        ConditionLine(Icons.Default.WbSunny,          "Sunlight",     sunlight,    plant.sunlight)
        SoftDivider()
        ConditionLine(Icons.Default.WaterDrop,         "Humidity",     humidity,    plant.humidity)
        SoftDivider()
        ConditionLine(Icons.Default.DeviceThermostat,  "Temperature",  temperature, plant.temperature)
    }
}

@Composable
fun ConditionLine(icon: ImageVector, label: String, roomValue: String, plantValue: String) {
    val isOk = roomValue == plantValue
    val accentColor = if (isOk) Color(0xFF2F7D46) else Color(0xFFC62828)
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(imageVector = icon, contentDescription = null, tint = accentColor.copy(alpha = 0.75f), modifier = Modifier.size(30.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(label, color = accentColor, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                if (isOk) "good match ($roomValue)" else "needs $plantValue • your room has $roomValue",
                color = TextMuted, fontSize = 13.sp, lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun SoftDivider() {
    Divider(color = BorderCard, thickness = 1.dp)
}

fun compatibilityScore(plant: CatalogPlant, sunlight: String, humidity: String, temperature: String): Int {
    var score = 0
    if (plant.sunlight == sunlight) score++
    if (plant.humidity == humidity) score++
    if (plant.temperature == temperature) score++
    return score
}

fun compatibilityDescription(score: Int) = when (score) {
    3    -> "This plant should thrive in your room conditions."
    2    -> "This plant can work, but one condition may need adjustment."
    1    -> "This plant may struggle in your room."
    else -> "This plant does not match your current room conditions."
}

fun LazyListScope.RecommendationGroup(title: String, plants: List<Pair<CatalogPlant, Int>>) {
    if (plants.isEmpty()) return
    val description = when (title) {
        "PERFECT MATCH" -> "These plants should thrive in your room conditions."
        "GOOD MATCH"    -> "These plants can work, but one condition may need adjustment."
        else            -> "These plants may struggle in your current conditions."
    }
    val headerColor = when (title) { "PERFECT MATCH" -> Color(0xFF9AC8A0); "GOOD MATCH" -> Color(0xFFFFD43B); else -> Color(0xFFE89A8A) }
    val cardColor   = when (title) { "PERFECT MATCH" -> Color(0xFFF0F8EE); "GOOD MATCH" -> Color(0xFFFFF8D8); else -> Color(0xFFFFEFEC) }

    item {
        Box(modifier = Modifier.fillMaxWidth().shadow(2.dp, RoundedCornerShape(18.dp)).background(headerColor, RoundedCornerShape(18.dp)).padding(horizontal = 18.dp, vertical = 12.dp)) {
            Text(title, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(description, color = TextMuted, fontSize = 13.sp, lineHeight = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))
    }

    items(plants) { (plant, score) ->
        RecommendationCard(plant = plant, score = score, cardColor = cardColor)
    }

    item { Spacer(modifier = Modifier.height(12.dp)) }
}

@Composable
fun RecommendationCard(plant: CatalogPlant, score: Int, cardColor: Color) {
    val badgeColor = when (score) { 3 -> Color(0xFF9AC8A0); 2 -> Color(0xFFFFD43B); else -> Color(0xFFE89A8A) }
    Column(
        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
            .shadow(2.dp, RoundedCornerShape(18.dp))
            .background(cardColor, RoundedCornerShape(18.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(plant.name, modifier = Modifier.weight(1f), color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Box(modifier = Modifier.background(badgeColor, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 5.dp)) {
                Text("$score/3", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text("Needs: ${plant.sunlight} sunlight • ${plant.humidity} humidity • ${plant.temperature} temperature", color = TextMuted, fontSize = 12.sp, lineHeight = 17.sp)
    }
}