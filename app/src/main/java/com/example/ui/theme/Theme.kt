package com.example.ui.theme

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

private val DarkColorScheme =
  darkColorScheme(
    primary = Green80,
    secondary = GreenGrey80,
    tertiary = WarmSand80,
    background = Color(0xFF1B231C),
    surface = Color(0xFF232D24),
    onPrimary = Color(0xFF1B2E1C),
    onSecondary = Color(0xFF1B2E1C),
    onTertiary = Color(0xFF1B2E1C),
    onBackground = Color(0xFFE8F5E9),
    onSurface = Color(0xFFE8F5E9)
  )

private val LightColorScheme =
  lightColorScheme(
    primary = GardenGreenPrimary,
    secondary = GardenGreenLight,
    tertiary = AccentOrange,
    background = GardenBackground,
    surface = GardenCardBg,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = GardenTextDark,
    onSurface = GardenTextDark
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Prefer our beautiful cohesive botanical colors instead of dynamic OS colors
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
