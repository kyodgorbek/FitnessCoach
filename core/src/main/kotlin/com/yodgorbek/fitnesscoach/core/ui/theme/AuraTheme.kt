package com.yodgorbek.fitnesscoach.core.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

enum class AuraType {
    ELECTRIC_BLUE,
    ZEN_GREEN,
    PURE_BLACK
}

val ElectricBlueScheme = darkColorScheme(
    primary = Color(0xFF448AFF),
    secondary = Color(0xFF00BCD4),
    tertiary = Color(0xFF2979FF),
    background = Color(0xFF0D1117),
    surface = Color(0xFF161B22)
)

val ZenGreenScheme = darkColorScheme(
    primary = Color(0xFF00E676),
    secondary = Color(0xFF1DE9B6),
    tertiary = Color(0xFF00C853),
    background = Color(0xFF0A0F0D),
    surface = Color(0xFF0F1A15)
)

val PureBlackScheme = darkColorScheme(
    primary = Color(0xFFFFFFFF),
    secondary = Color(0xFF757575),
    tertiary = Color(0xFFBDBDBD),
    background = Color(0xFF000000),
    surface = Color(0xFF121212)
)

fun getAuraScheme(type: AuraType): ColorScheme {
    return when (type) {
        AuraType.ELECTRIC_BLUE -> ElectricBlueScheme
        AuraType.ZEN_GREEN -> ZenGreenScheme
        AuraType.PURE_BLACK -> PureBlackScheme
    }
}
