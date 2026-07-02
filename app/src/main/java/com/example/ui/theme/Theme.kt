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
    primary = PrimaryOCS,
    secondary = SecondaryOCS,
    background = BackgroundOCS,
    surface = SurfaceOCS,
    onPrimary = Color.White,
    onSecondary = Color.White
  )

private val LightColorScheme =
  lightColorScheme(
    primary = PrimaryOCS,
    secondary = SecondaryOCS,
    background = BackgroundOCS,
    surface = SurfaceOCS,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextDarkOCS,
    onSurface = TextDarkOCS
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Set default to false to always use the corporate OCS styling consistently
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) {
    // We can use LightColorScheme as the primary design is light, or fallback
    LightColorScheme 
  } else {
    LightColorScheme
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
