package com.example.plantmate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.plantmate.R
import androidx.compose.foundation.Image
import androidx.navigation.NavController
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.clickable
import com.example.plantmate.viewmodel.PlantViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.draw.clip

@Composable
fun HomeScreen(
    navController: NavController,
    plantViewModel: PlantViewModel
) {
    val plants by plantViewModel.plants.collectAsState(initial = emptyList())
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFDF8))
            .padding(20.dp)
    ) {
        TopBar(navController)

        Spacer(modifier = Modifier.height(28.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            items(plants) { plant ->
                PlantCard(
                    imageUrl = plant.imageUrl,
                    name = plant.name,
                    statusColor = getStatusColor(plant.status),
                    onInfoClick = {
                        navController.navigate("plant/${plant.id}/care")
                    }
                )

                Spacer(modifier = Modifier.height(18.dp))
            }
        }

        BottomActions(navController)
    }
}

@Composable
fun TopBar(navController: NavController) {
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
            text = "YOUR GARDEN",
            modifier = Modifier.weight(1f),
            color = Color(0xFF1F3D24),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 3.sp
        )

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
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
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
                    .border(
                        2.dp,
                        Color(0xFFDCEFD8),
                        RoundedCornerShape(18.dp)
                    )
            )


            Spacer(modifier = Modifier.width(24.dp))

            Text(
                text = name,
                modifier = Modifier.weight(1f),
                color = Color(0xFF1F3D24),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(statusColor, CircleShape)
                )

                Spacer(modifier = Modifier.width(10.dp))

                IconButton(onClick = onInfoClick) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Plant information",
                        tint = Color(0xFF1F3D24),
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
            .padding(bottom = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        ActionButton(
            icon = Icons.Default.Add,
            title = "ADD PLANT",
            subtitle = null,
            onClick = { navController.navigate("add_plant") }
        )

        ActionButton(
            icon = Icons.Default.ShoppingCart,
            title = "STORE ASSISTANT",
            subtitle = null,
            onClick = { navController.navigate("store_assistant") }
        )
    }
}

@Composable
fun ActionButton(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier.clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(76.dp)
                .background(Color(0xFFF1F6EA), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0xFFD5DDCC), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = Color(0xFF1F3D24),
                modifier = Modifier.size(44.dp)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = title,
            color = Color(0xFF1F3D24),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )

        if (subtitle != null) {
            Text(
                text = subtitle,
                color = Color(0xFF6A7566),
                fontSize = 12.sp,
                lineHeight = 15.sp
            )
        }
    }
}

//fun getPlantDrawable(imageName: String): Int {
//    return when (imageName) {
//        "rubber_plant" -> R.drawable.rubber_plant
//        "alocasia" -> R.drawable.alocasia
//        else -> R.drawable.alocasia
//    }
//}

fun getStatusColor(status: String): Color {
    return when (status) {
        "warning" -> Color(0xFFFFD43B)
        "ok" -> Color(0xFF9AC8A0)
        else -> Color(0xFF9AC8A0)
    }
}