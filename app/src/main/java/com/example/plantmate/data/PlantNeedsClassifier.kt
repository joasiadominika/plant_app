package com.example.plantmate.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

enum class SunNeed {
    FULL_SUN,
    PART_SUN,
    INDIRECT_LIGHT,
    SHADE,
    UNKNOWN
}

enum class WaterNeed {
    HIGH,
    MEDIUM,
    LOW,
    UNKNOWN
}

fun detectSunNeed(text: String?): SunNeed {
    val value = text?.lowercase() ?: ""

    return when {
        "full sun" in value || "direct sunlight" in value -> SunNeed.FULL_SUN

        "bright, indirect" in value ||
                "bright indirect" in value ||
                "indirect sunlight" in value -> SunNeed.INDIRECT_LIGHT

        "partial sunlight" in value ||
                "part sun" in value ||
                "part shade" in value ||
                "dappled" in value -> SunNeed.PART_SUN

        "shade" in value ||
                "low light" in value -> SunNeed.SHADE

        else -> SunNeed.UNKNOWN
    }
}

fun detectWaterNeed(text: String?): WaterNeed {
    val value = text?.lowercase() ?: ""

    return when {
        "every 2" in value ||
                "every 3" in value ||
                "keep moist" in value ||
                "regular watering" in value ||
                "slightly moist" in value -> WaterNeed.HIGH

        "every 4" in value ||
                "every 5" in value ||
                "every 6" in value ||
                "every 7" in value ||
                "average" in value -> WaterNeed.MEDIUM

        "dry out" in value ||
                "drought" in value ||
                "little water" in value ||
                "minimum" in value ||
                "sparingly" in value -> WaterNeed.LOW

        else -> WaterNeed.UNKNOWN
    }
}

fun getSunIconFromText(text: String?): ImageVector {
    return when (detectSunNeed(text)) {
        SunNeed.FULL_SUN -> Icons.Default.WbSunny
        SunNeed.PART_SUN -> Icons.Default.Brightness6
        SunNeed.INDIRECT_LIGHT -> Icons.Default.FilterDrama
        SunNeed.SHADE -> Icons.Default.Cloud
        SunNeed.UNKNOWN -> Icons.Default.Help
    }
}

fun getWaterIconFromText(text: String?): ImageVector {
    return when (detectWaterNeed(text)) {
        WaterNeed.HIGH -> Icons.Default.WaterDrop
        WaterNeed.MEDIUM -> Icons.Default.Opacity
        WaterNeed.LOW -> Icons.Default.InvertColorsOff
        WaterNeed.UNKNOWN -> Icons.Default.Help
    }
}