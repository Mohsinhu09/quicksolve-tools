package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = Navy900,
    onPrimary = PureWhite,
    primaryContainer = Sky100,
    onPrimaryContainer = Navy900,
    secondary = Sky500,
    onSecondary = PureWhite,
    secondaryContainer = Sky50,
    onSecondaryContainer = Navy800,
    tertiary = Sky400,
    onTertiary = PureWhite,
    tertiaryContainer = Sky200,
    onTertiaryContainer = Navy950,
    background = IceBackground,
    onBackground = Slate900,
    surface = PureWhite,
    onSurface = Slate900,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = Slate600,
    outline = BorderBlue,
    outlineVariant = SurfaceMuted,
    error = Crimson600,
    onError = PureWhite,
    errorContainer = Crimson100,
    onErrorContainer = Crimson600,
)

private val DarkColorScheme = darkColorScheme(
    primary = Sky300,
    onPrimary = Navy950,
    primaryContainer = Navy800,
    onPrimaryContainer = Sky100,
    secondary = Sky400,
    onSecondary = Navy950,
    secondaryContainer = Navy700,
    onSecondaryContainer = Sky100,
    tertiary = Sky200,
    onTertiary = Navy950,
    background = Navy950,
    onBackground = PureWhite,
    surface = Navy900,
    onSurface = PureWhite,
    surfaceVariant = Navy800,
    onSurfaceVariant = Sky200,
    outline = Navy700,
    outlineVariant = Navy800,
    error = Crimson100,
    onError = Crimson600,
    errorContainer = Crimson600,
    onErrorContainer = PureWhite,
)

val QuickSolveShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun QuickSolveTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuickSolveTypography,
        shapes = QuickSolveShapes,
        content = content,
    )
}
