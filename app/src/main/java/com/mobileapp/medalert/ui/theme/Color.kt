package com.mobileapp.medalert.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LightColors = lightColorScheme(
    primary = Color(0xFF00695C),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFCDEDE6),
    onPrimaryContainer = Color(0xFF00201B),
    secondary = Color(0xFF4A6360),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCCE8E3),
    onSecondaryContainer = Color(0xFF05201D),
    tertiary = Color(0xFF8A5100),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFE8B8),
    onTertiaryContainer = Color(0xFF2C1700),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF0F5F3),
    onBackground = Color(0xFF161D1C),
    surface = Color(0xFFF0F5F3),
    onSurface = Color(0xFF161D1C),
    surfaceVariant = Color(0xFFDAE5E2),
    onSurfaceVariant = Color(0xFF3F4947),
    outline = Color(0xFF6F7977),
    outlineVariant = Color(0xFFBEC9C6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFF8FBFA),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFE3EBE8)
)

val DarkColors = darkColorScheme(
    primary = Color(0xFF6DD5C3),
    onPrimary = Color(0xFF00372F),
    primaryContainer = Color(0xFF005046),
    onPrimaryContainer = Color(0xFFCDEDE6),
    secondary = Color(0xFFB0CCC7),
    onSecondary = Color(0xFF1C3532),
    secondaryContainer = Color(0xFF324B48),
    onSecondaryContainer = Color(0xFFCCE8E3),
    tertiary = Color(0xFFFFB95C),
    onTertiary = Color(0xFF492900),
    tertiaryContainer = Color(0xFF673D00),
    onTertiaryContainer = Color(0xFFFFDDB8),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E1514),
    onBackground = Color(0xFFDDE4E1),
    surface = Color(0xFF0E1514),
    onSurface = Color(0xFFDDE4E1),
    surfaceVariant = Color(0xFF3F4947),
    onSurfaceVariant = Color(0xFFBEC9C6),
    outline = Color(0xFF899390),
    outlineVariant = Color(0xFF3F4947),
    surfaceContainerLowest = Color(0xFF090F0E),
    surfaceContainerLow = Color(0xFF182120),
    surfaceContainer = Color(0xFF1B2524),
    surfaceContainerHigh = Color(0xFF263130),
    surfaceContainerHighest = Color(0xFF313B3B)
)

/** Extra colours for statuses that Material 3 does not have: success (green) and warning (amber). */
@Immutable
data class StatusColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color
)

val LightStatusColors = StatusColors(
    success = Color(0xFF2E7D4F),
    successContainer = Color(0xFFD6F2DD),
    onSuccessContainer = Color(0xFF0B3D1A),
    warning = Color(0xFF9A6200),
    warningContainer = Color(0xFFFFE8B8),
    onWarningContainer = Color(0xFF3A2400)
)

val DarkStatusColors = StatusColors(
    success = Color(0xFF7FD6A0),
    successContainer = Color(0xFF1E4A31),
    onSuccessContainer = Color(0xFFC4EFD2),
    warning = Color(0xFFFFC857),
    warningContainer = Color(0xFF4A3500),
    onWarningContainer = Color(0xFFFFE2A0)
)

val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

object AppColors {
    val status: StatusColors
        @Composable get() = LocalStatusColors.current
}