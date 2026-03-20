package com.yodgorbek.fitnesscoach.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary         = Color(0xFF6EE7B7),
    onPrimary       = Color(0xFF003828),
    primaryContainer= Color(0xFF005140),
    secondary       = Color(0xFF86EFAC),
    background      = Color(0xFF0F1117),
    surface         = Color(0xFF1A1D27),
    surfaceVariant  = Color(0xFF252836),
    onBackground    = Color(0xFFE8EAF0),
    onSurface       = Color(0xFFE8EAF0),
    onSurfaceVariant= Color(0xFFB0B4C8)
)

private val LightColorScheme = lightColorScheme(
    primary         = Color(0xFF059669),
    onPrimary       = Color(0xFFFFFFFF),
    primaryContainer= Color(0xFFD1FAE5),
    secondary       = Color(0xFF10B981),
    background      = Color(0xFFF8FAFC),
    surface         = Color(0xFFFFFFFF),
    surfaceVariant  = Color(0xFFF1F5F9),
    onBackground    = Color(0xFF0F172A),
    onSurface       = Color(0xFF0F172A),
    onSurfaceVariant= Color(0xFF475569)
)

@Composable
fun FitnessCoachTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    aura: AuraType = AuraType.PURE_BLACK,
    content: @Composable () -> Unit
) {
    val auraColor = when(aura) {
        AuraType.ELECTRIC_BLUE -> Color(0xFF448AFF)
        AuraType.ZEN_GREEN -> Color(0xFF00E676)
        AuraType.PURE_BLACK -> if (darkTheme) Color(0xFF6EE7B7) else Color(0xFF059669)
    }
    
    val baseScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val colorScheme = baseScheme.copy(primary = auraColor)
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography(),
        content     = content
    )
}
