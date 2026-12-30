package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HappyWoolColorScheme = lightColorScheme(
    primary = CraftBluePrimary,
    onPrimary = CreamCard,
    primaryContainer = CraftBlueLight,
    onPrimaryContainer = CraftBlueDeep,
    secondary = WoodPrimary,
    onSecondary = CreamCard,
    secondaryContainer = CreamCard,
    onSecondaryContainer = WoodDark,
    tertiary = GoldCoin,
    onTertiary = InkCharcoal,
    background = CreamBackground,
    onBackground = InkCharcoal,
    surface = CreamCard,
    onSurface = InkCharcoal,
    surfaceVariant = CreamStripe,
    onSurfaceVariant = InkWarmBrown,
    outline = CreamCardBorder,
    error = HeartRose,
    onError = CreamCard,
)

private val HappyWoolShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun HappyWoolTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HappyWoolColorScheme,
        typography = Typography,
        shapes = HappyWoolShapes,
        content = content
    )
}
