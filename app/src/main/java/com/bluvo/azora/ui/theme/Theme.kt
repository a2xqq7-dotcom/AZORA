package com.bluvo.azora.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

@Immutable
class AzoraColors(
    val isDark: Boolean,
    val bgTop: Color, val bgMid: Color, val bgBottom: Color,
    val glassTop: Color, val glassBottom: Color,
    val borderA: Color, val borderB: Color,
    val shadow: Color, val track: Color,
    val text: Color, val textDim: Color,
    val accent: Color, val accent2: Color,
    val btnA: Color, val btnB: Color, val onAccent: Color,
    val warn: Color, val danger: Color, val ok: Color,
    val blob1: Color, val blob2: Color,
)

val LightAzora = AzoraColors(
    isDark = false,
    bgTop = Color(0xFFF2FAFF), bgMid = Color(0xFFCBE9FD), bgBottom = Color(0xFFB0D6F3),
    glassTop = Color.White.copy(alpha = 0.72f), glassBottom = Color.White.copy(alpha = 0.38f),
    borderA = Color.White.copy(alpha = 0.95f), borderB = Color.White.copy(alpha = 0.25f),
    shadow = Color(0xFF3B82C4).copy(alpha = 0.30f), track = Color.White.copy(alpha = 0.55f),
    text = Color(0xFF0B2A45), textDim = Color(0xFF47667F),
    accent = Color(0xFF2B7DC0), accent2 = Color(0xFF6FB6EA),
    btnA = Color(0xFF3A8FD1), btnB = Color(0xFF2B7DC0), onAccent = Color.White,
    warn = Color(0xFFE59A1F), danger = Color(0xFFD8483F), ok = Color(0xFF2E9E73),
    blob1 = Color.White.copy(alpha = 0.75f), blob2 = Color(0xFF8CCBF5).copy(alpha = 0.65f),
)

val DarkAzora = AzoraColors(
    isDark = true,
    bgTop = Color(0xFF06121D), bgMid = Color(0xFF0A1E31), bgBottom = Color(0xFF0F2B45),
    glassTop = Color.White.copy(alpha = 0.14f), glassBottom = Color.White.copy(alpha = 0.05f),
    borderA = Color.White.copy(alpha = 0.35f), borderB = Color.White.copy(alpha = 0.06f),
    shadow = Color.Black.copy(alpha = 0.55f), track = Color.White.copy(alpha = 0.10f),
    text = Color(0xFFEAF6FF), textDim = Color(0xFF9DB8CE),
    accent = Color(0xFF7CC4F4), accent2 = Color(0xFFCBE9FD),
    btnA = Color(0xFF9AD3F8), btnB = Color(0xFF7CC4F4), onAccent = Color(0xFF06121D),
    warn = Color(0xFFF2B24C), danger = Color(0xFFFF7A70), ok = Color(0xFF5CD0A5),
    blob1 = Color(0xFF1D5E96).copy(alpha = 0.55f), blob2 = Color(0xFF2B7DC0).copy(alpha = 0.35f),
)

val LocalAzora = staticCompositionLocalOf { LightAzora }

object Azora {
    val colors: AzoraColors
        @Composable @ReadOnlyComposable get() = LocalAzora.current
}

@Composable
fun AzoraTheme(dark: Boolean, content: @Composable () -> Unit) {
    val c = if (dark) DarkAzora else LightAzora
    val scheme = if (dark) {
        darkColorScheme(primary = c.accent, background = c.bgTop, surface = c.bgMid, onSurface = c.text)
    } else {
        lightColorScheme(primary = c.accent, background = c.bgTop, surface = c.bgMid, onSurface = c.text)
    }
    // Arabic-only for now. When English is added, derive this from the current locale instead.
    CompositionLocalProvider(
        LocalAzora provides c,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
