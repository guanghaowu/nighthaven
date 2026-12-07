package com.nighthaven.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object NightPalette {
    val ObsidianBg = Color(0xFF0B0D12)
    val DeepSurface = Color(0xFF141821)
    val ElevatedCard = Color(0xFF1B212E)
    val SubtleBorder = Color(0xFF283042)
    val CandleAmber = Color(0xFFF4B860)
    val SoftEmber = Color(0xFFD98A4E)
    val WarmLinen = Color(0xFFF3EAE0)
    val MutedAsh = Color(0xFF9AA0AE)
    val CalmSage = Color(0xFF7FB69E)
    val GentleCoral = Color(0xFFE08B7B)
}

private val NightColorScheme = darkColorScheme(
    primary = NightPalette.CandleAmber,
    onPrimary = Color(0xFF1A1208),
    secondary = NightPalette.CalmSage,
    onSecondary = Color(0xFF0A1711),
    background = NightPalette.ObsidianBg,
    onBackground = NightPalette.WarmLinen,
    surface = NightPalette.DeepSurface,
    onSurface = NightPalette.WarmLinen,
    surfaceVariant = NightPalette.ElevatedCard,
    onSurfaceVariant = NightPalette.MutedAsh,
    outline = NightPalette.SubtleBorder,
    error = NightPalette.GentleCoral
)

@Composable
fun NightHavenTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NightColorScheme,
        content = content
    )
}
