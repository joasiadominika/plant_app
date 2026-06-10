package com.example.plantmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.plantmate.data.PlantJson
import com.example.plantmate.data.PlantJsonLoader
import com.example.plantmate.viewmodel.PlantViewModel

@Composable
fun AddPlantScreen(
    navController: NavController,
    plantViewModel: PlantViewModel
) {
    val context = LocalContext.current

    var plantName by remember { mutableStateOf("") }
    var selectedPlant by remember { mutableStateOf<PlantJson?>(null) }

    val plants = remember {
        PlantJsonLoader.loadPlants(context)
    }

    val filteredPlants = remember(plantName, plants) {
        if (plantName.isBlank()) {
            plants
        } else {
            plants.filter { plant ->
                plant.common_name?.contains(plantName, ignoreCase = true) == true ||
                        plant.searched_name.contains(plantName, ignoreCase = true) ||
                        plant.scientific_name?.any {
                            it.contains(plantName, ignoreCase = true)
                        } == true
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFDF8))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "ADD PLANT",
                modifier = Modifier.weight(1f),
                color = Color(0xFF1F3D24),
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )

            IconButton(onClick = { navController.navigate("home") }) {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home",
                    tint = Color(0xFF2F7D46)
                )
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = plantName,
            onValueChange = {
                plantName = it
                selectedPlant = null
            },
            label = { Text("Plant name") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Choose plant:",
            color = Color(0xFF1F3D24),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 300.dp)
        ) {
            items(filteredPlants) { plant ->
                val displayName = plant.common_name ?: plant.searched_name

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            selectedPlant = plant
                            plantName = displayName
                        },
                    colors = CardDefaults.cardColors(
                        containerColor =
                            if (selectedPlant?.id == plant.id)
                                Color(0xFFDDE6FF)
                            else
                                Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = displayName,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1F3D24)
                        )

                        plant.scientific_name?.firstOrNull()?.let {
                            Text(
                                text = it,
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val plantToSave = selectedPlant

                if (plantToSave != null) {
                    val sections = plantToSave.care_guide
                        ?.firstOrNull()
                        ?.section
                        ?: emptyList()

                    val pruning = sections.find { it.type == "pruning" }?.description
                    val sunlightInfo = sections.find { it.type == "sunlight" }?.description
                    val wateringInfo = sections.find { it.type == "watering" }?.description

                    plantViewModel.addPlant(
                        name = plantToSave.common_name ?: plantToSave.searched_name,
                        imageUrl = plantToSave.image_url,
                        status = "ok",
                        scientificName = plantToSave.scientific_name?.firstOrNull(),
                        description = plantToSave.description,
                        pruning = pruning,
                        sunlightInfo = sunlightInfo,
                        wateringInfo = wateringInfo,
                        care_instructions = plantToSave.care_instructions
                    )

                    navController.navigate("home")
                }
            },
            enabled = selectedPlant != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("SAVE PLANT")
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedButton(
            onClick = {
                navController.navigate("home")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("CANCEL")
        }
    }
}