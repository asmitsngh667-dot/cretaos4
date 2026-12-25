package com.cretaos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class CretaStyle(val title: String, val accent: Long, val background: Long) {
    BLACK("Premium Black", 0xFFC5CCD6, 0xFF000000),
    SPORT("Sport", 0xFFE5533D, 0xFF0D0B0C),
    BLUE("Hyundai Blue", 0xFF2F8CFF, 0xFF04101F),
    SILVER("Silver Luxury", 0xFFE3E6EA, 0xFF1B1E23),
    NIGHT("Night Drive", 0xFF3E6FA8, 0xFF020305),
}

@Composable
fun CretaTheme(style: CretaStyle = CretaStyle.BLUE, day: Boolean = false, accent: Long = 0L, night: Long = 0L, content: @Composable () -> Unit) =
    MaterialTheme(
        colorScheme = if (day) lightColorScheme(primary = Color(0xFF0B57A4)) else darkColorScheme(
            primary = Color(if (accent != 0L) accent else style.accent),
            onPrimary = Color.Black,
            background = Color(if (night != 0L) night else style.background),
            onBackground = Color.White,
            onSurface = Color.White,
        ),
        content = content,
    )
