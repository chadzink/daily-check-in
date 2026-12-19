package com.dailycheckin.android.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DailyCheckInDarkColorScheme = darkColorScheme(
    primary = BrandIndigo,
    onPrimary = PureWhite,
    primaryContainer = IndigoBright.copy(alpha = 0.2f),
    onPrimaryContainer = CrispSnow,
    secondary = SkyElectric,
    onSecondary = PureWhite,
    tertiary = Violet,
    onTertiary = PureWhite,
    background = DeepSlateCanvas,
    onBackground = CrispSnow,
    surface = MidnightSurface,
    onSurface = CrispSnow,
    surfaceVariant = SurfaceContainer,
    onSurfaceVariant = CoolSilver,
    outline = SurfaceElevated,
    outlineVariant = SurfaceContainer,
    error = Rose,
    onError = PureWhite
)

@Composable
fun DailyCheckInTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DailyCheckInDarkColorScheme,
        typography = DailyCheckInTypography,
        content = content
    )
}
