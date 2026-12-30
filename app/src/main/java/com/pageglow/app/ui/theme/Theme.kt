package com.pageglow.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Color(0xFF6B4F35),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFF3DFCB),
    onPrimaryContainer = Color(0xFF241608),
    secondary = Color(0xFF5D5348),
    background = Color(0xFFFCF9F5),
    surface = Color(0xFFFCF9F5)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFD9BE9F),
    onPrimary = Color(0xFF3A2816),
    primaryContainer = Color(0xFF523B24),
    onPrimaryContainer = Color(0xFFF3DFCB),
    secondary = Color(0xFFCBBFB2),
    background = Color(0xFF151311),
    surface = Color(0xFF151311)
)

@Composable
fun PageGlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
