package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CityGoDarkColorScheme = darkColorScheme(
    primary = CityGoTurquoise,
    onPrimary = CityGoDeepTeal,
    primaryContainer = CityGoLagoonTeal,
    onPrimaryContainer = CityGoMintWhite,
    secondary = CityGoGold,
    onSecondary = CityGoDeepTeal,
    secondaryContainer = CityGoGoldDeep,
    onSecondaryContainer = CityGoGold,
    tertiary = CityGoTurquoiseDark,
    onTertiary = CityGoMintWhite,
    background = CityGoDeepTeal,
    onBackground = CityGoMintWhite,
    surface = CityGoCardTeal,
    onSurface = CityGoMintWhite,
    surfaceVariant = CityGoCardTealAlt,
    onSurfaceVariant = CityGoMintMuted,
    outline = CityGoBorderTeal,
    outlineVariant = CityGoLagoonTeal,
    error = CityGoError,
    onError = CityGoDeepTeal,
    errorContainer = CityGoErrorContainer,
    onErrorContainer = CityGoError,
)

private val CityGoShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun CityGoPublishTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CityGoDarkColorScheme,
        typography = CityGoTypography,
        shapes = CityGoShapes,
        content = content,
    )
}
