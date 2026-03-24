package app.ui.utils

import androidx.compose.ui.graphics.Color

fun getColorForType(displayColor: String?): Color {
    return when (displayColor?.lowercase()) {
        "green" -> Color(0xFF4CAF50)
        "blue" -> Color(0xFF2196F3)
        "purple" -> Color(0xFF9C27B0)
        "red" -> Color(0xFFE91E63)
        "orange" -> Color(0xFFFF9800)
        else -> Color(0xFF757575)
    }
}