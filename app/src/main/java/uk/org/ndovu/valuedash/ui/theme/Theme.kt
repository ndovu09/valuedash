package uk.org.ndovu.valuedash.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class ThemeMode {
    LIGHT,
    DARK,
    HIGH_CONTRAST,
    GROCERY_LIST
}

private val LightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = Color.White,
    secondary = LightSecondary,
    onSecondary = Color.Black,
    tertiary = LightTertiary,
    onTertiary = Color.White,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    outline = LightBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = Color.Black,
    secondary = DarkSecondary,
    onSecondary = Color.Black,
    tertiary = DarkTertiary,
    onTertiary = Color.Black,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    outline = DarkBorder
)

private val HighContrastColorScheme = lightColorScheme(
    primary = HighContrastPrimary,
    onPrimary = Color.White,
    secondary = HighContrastSecondary,
    onSecondary = Color.White,
    background = HighContrastBackground,
    onBackground = HighContrastOnBackground,
    surface = HighContrastSurface,
    onSurface = HighContrastOnSurface,
    outline = HighContrastBorder
)

private val GroceryListColorScheme = lightColorScheme(
    primary = GroceryListPrimary,
    onPrimary = Color.White,
    secondary = GroceryListSecondary,
    onSecondary = Color.White,
    background = GroceryListBackground,
    onBackground = GroceryListOnBackground,
    surface = GroceryListSurface,
    onSurface = GroceryListOnSurface,
    outline = GroceryListBorder
)

@Composable
fun ValueDashTheme(
    themeMode: ThemeMode = ThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val colorScheme: ColorScheme = when (themeMode) {
        ThemeMode.LIGHT -> LightColorScheme
        ThemeMode.DARK -> DarkColorScheme
        ThemeMode.HIGH_CONTRAST -> HighContrastColorScheme
        ThemeMode.GROCERY_LIST -> GroceryListColorScheme
    }

    val typography = when (themeMode) {
        ThemeMode.HIGH_CONTRAST -> HighContrastTypography
        ThemeMode.GROCERY_LIST -> GroceryListTypography
        else -> DefaultTypography
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
