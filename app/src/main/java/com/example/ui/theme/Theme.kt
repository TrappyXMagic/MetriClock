package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = SignalOrange,
    onPrimary = Color(0xFF1A0902),
    primaryContainer = SignalOrangeSoft,
    onPrimaryContainer = Color(0xFFFFD8C7),
    secondary = QuartzTealBright,
    onSecondary = Color(0xFF04201C),
    secondaryContainer = QuartzTealDarkContainer,
    onSecondaryContainer = Color(0xFFA7F3EB),
    tertiary = ChronometerGold,
    background = CarbonBackground,
    onBackground = BoneText,
    surface = SlateSurface,
    onSurface = BoneText,
    surfaceVariant = GraphiteContainer,
    onSurfaceVariant = SteelMutedText,
    surfaceContainerLow = SlateSurface,
    surfaceContainer = GraphiteContainer,
    surfaceContainerHigh = GraphiteHigh,
    outline = DarkOutline,
    outlineVariant = DarkOutline,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = SignalOrange,
    onPrimary = Color.White,
    primaryContainer = SignalOrangeLightContainer,
    onPrimaryContainer = Color(0xFF5C1E04),
    secondary = QuartzTeal,
    onSecondary = Color.White,
    secondaryContainer = QuartzTealLightContainer,
    onSecondaryContainer = Color(0xFF063A34),
    tertiary = ChronometerGold,
    background = AlabasterBackground,
    onBackground = InkText,
    surface = PaperSurface,
    onSurface = InkText,
    surfaceVariant = StoneContainer,
    onSurfaceVariant = SlateMutedText,
    surfaceContainerLow = PaperSurface,
    surfaceContainer = StoneContainer,
    surfaceContainerHigh = StoneHigh,
    outline = LightOutline,
    outlineVariant = LightOutline,
  )

@Composable
fun MetricClockTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = MetricClockTypography,
    content = content,
  )
}
