package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape

private val LuxuryDarkColorScheme = darkColorScheme(
    primary = GoldPrimary,
    onPrimary = NavyMidnight,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = GoldBright,
    secondary = SilverLight,
    onSecondary = NavyMidnight,
    secondaryContainer = NavyElevated,
    onSecondaryContainer = SilverLight,
    tertiary = GoldBright,
    onTertiary = NavyMidnight,
    background = NavyMidnight,
    onBackground = IvoryWhite,
    surface = NavyDeep,
    onSurface = IvoryWhite,
    surfaceVariant = NavyCard,
    onSurfaceVariant = SilverMuted,
    outline = NavyBorder,
    outlineVariant = SlateDark,
    error = CrimsonError,
    onError = PureWhite
)

private val LuxuryLightColorScheme = lightColorScheme(
    primary = NavyDeep,
    onPrimary = PureWhite,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = NavyMidnight,
    secondary = GoldMuted,
    onSecondary = PureWhite,
    secondaryContainer = ColorTokens.GoldSoftLight,
    onSecondaryContainer = NavyMidnight,
    tertiary = GoldPrimary,
    onTertiary = NavyMidnight,
    background = LightBackground,
    onBackground = NavyMidnight,
    surface = LightSurface,
    onSurface = NavyMidnight,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = SlateDark,
    outline = SilverMuted,
    error = CrimsonError,
    onError = PureWhite
)

private object ColorTokens {
    val GoldSoftLight = androidx.compose.ui.graphics.Color(0xFFF7EED3)
}

val MdShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MdEliteCvTheme(
    darkTheme: Boolean = true,
    isRtlLanguage: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) LuxuryDarkColorScheme else LuxuryLightColorScheme
    val typography = buildAppTypography(isRtlLanguage)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = MdShapes,
        content = content
    )
}
