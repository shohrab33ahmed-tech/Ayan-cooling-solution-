package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = AyanPrimaryDark,
    secondary = AyanSecondaryDark,
    tertiary = AyanTertiaryDark,
    background = AyanBackgroundDark,
    surface = AyanSurfaceDark,
    onPrimary = AyanOnPrimaryDark,
    onSecondary = AyanOnSecondaryDark,
    onBackground = AyanOnBackgroundDark,
    onSurface = AyanOnBackgroundDark
  )

private val LightColorScheme =
  lightColorScheme(
    primary = AyanPrimary,
    secondary = AyanSecondary,
    tertiary = AyanTertiary,
    background = AyanBackground,
    surface = AyanSurface,
    onPrimary = AyanOnPrimary,
    onSecondary = AyanOnSecondary,
    onBackground = AyanOnBackground,
    onSurface = AyanOnBackground,
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disabled by default so brand Sapphire Blue & Cyan palette stays cohesive
  dynamicColor: Boolean = false,
  primaryColorOverride: androidx.compose.ui.graphics.Color? = null,
  content: @Composable () -> Unit,
) {
  val baseScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  val colorScheme = if (primaryColorOverride != null && !dynamicColor) {
    baseScheme.copy(primary = primaryColorOverride)
  } else {
    baseScheme
  }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
