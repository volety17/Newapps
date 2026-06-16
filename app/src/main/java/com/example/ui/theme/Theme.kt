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
    primary = ElectricLime,
    secondary = LaserCyan,
    tertiary = RoyalViolet,
    background = ObsidianBlack,
    surface = CharcoalGray,
    onPrimary = ObsidianBlack,
    onSecondary = ObsidianBlack,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    primaryContainer = CardSlate,
    onPrimaryContainer = ElectricLime,
    secondaryContainer = CardSlate,
    onSecondaryContainer = LaserCyan,
    surfaceVariant = CardSlate,
    onSurfaceVariant = Color(0xFFA0A0AB),
    outline = Color(0xFF2C2C35)
  )

private val LightColorScheme =
  darkColorScheme( // We map both to Premium Dark to preserve the Whoop/Strong/Apple Health high-end feel
    primary = ElectricLime,
    secondary = LaserCyan,
    tertiary = RoyalViolet,
    background = ObsidianBlack,
    surface = CharcoalGray,
    onPrimary = ObsidianBlack,
    onSecondary = ObsidianBlack,
    onTertiary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White,
    primaryContainer = CardSlate,
    onPrimaryContainer = ElectricLime,
    secondaryContainer = CardSlate,
    onSecondaryContainer = LaserCyan,
    surfaceVariant = CardSlate,
    onSurfaceVariant = Color(0xFFA0A0AB),
    outline = Color(0xFF2C2C35)
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic system color to preserve the custom Clean Minimalism branding identity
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

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
