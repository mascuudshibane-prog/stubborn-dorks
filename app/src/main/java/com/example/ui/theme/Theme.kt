package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ZafariDarkColorScheme = darkColorScheme(
    primary = ZafariRed,
    onPrimary = ZafariWhite,
    primaryContainer = ZafariRedDeep,
    onPrimaryContainer = ZafariWhite,
    secondary = ZafariRedBright,
    onSecondary = ZafariWhite,
    secondaryContainer = ZafariCharcoalHigh,
    onSecondaryContainer = ZafariWhite,
    tertiary = ZafariRedSoft,
    onTertiary = ZafariBlack,
    background = ZafariBlack,
    onBackground = ZafariWhite,
    surface = ZafariObsidian,
    onSurface = ZafariWhite,
    surfaceVariant = ZafariCharcoal,
    onSurfaceVariant = ZafariMuted,
    surfaceContainerLowest = ZafariBlack,
    surfaceContainerLow = ZafariObsidian,
    surfaceContainer = ZafariCharcoal,
    surfaceContainerHigh = ZafariCharcoalHigh,
    surfaceContainerHighest = ZafariCharcoalTop,
    outline = ZafariRedBorder,
    outlineVariant = ZafariCharcoalTop,
    error = ZafariRedBright,
    onError = ZafariWhite,
)

val ZafariShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ZafariTvTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ZafariDarkColorScheme,
        typography = ZafariTypography,
        shapes = ZafariShapes,
        content = content
    )
}
