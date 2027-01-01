package no.nils.nasost.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import no.nils.nasost.R

val PlusJakartaSans = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
)

private val DefaultTypography = Typography()
val NasOstTypography = Typography(
    displayLarge = DefaultTypography.displayLarge.copy(fontFamily = PlusJakartaSans),
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = PlusJakartaSans),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = PlusJakartaSans),
    headlineLarge = DefaultTypography.headlineLarge.copy(fontFamily = PlusJakartaSans),
    headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = PlusJakartaSans),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = PlusJakartaSans),
    titleLarge = DefaultTypography.titleLarge.copy(fontFamily = PlusJakartaSans),
    titleMedium = DefaultTypography.titleMedium.copy(fontFamily = PlusJakartaSans),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = PlusJakartaSans),
    bodyLarge = DefaultTypography.bodyLarge.copy(fontFamily = PlusJakartaSans),
    bodyMedium = DefaultTypography.bodyMedium.copy(fontFamily = PlusJakartaSans),
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = PlusJakartaSans),
    labelLarge = DefaultTypography.labelLarge.copy(fontFamily = PlusJakartaSans),
    labelMedium = DefaultTypography.labelMedium.copy(fontFamily = PlusJakartaSans),
    labelSmall = DefaultTypography.labelSmall.copy(fontFamily = PlusJakartaSans),
)

val ForestGreen = Color(0xFF1B3B2B)
val ForestGreenLight = Color(0xFF2D5A43)
val HunterOrange = Color(0xFFF97316)
val HunterOrangeLight = Color(0xFFFB923C)
val MossSurface = Color(0xFFF4F6F4)
val DarkForestBg = Color(0xFF101812)
val DarkForestSurface = Color(0xFF18231B)
val DarkForestSurfaceVariant = Color(0xFF233328)
val CockpitGreenAccent = Color(0xFF4ADE80)

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0E8D9),
    onPrimaryContainer = Color(0xFF0A2116),
    secondary = HunterOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0C2),
    onSecondaryContainer = Color(0xFF3A1A00),
    background = MossSurface,
    onBackground = Color(0xFF111C16),
    surface = Color.White,
    onSurface = Color(0xFF111C16),
    surfaceVariant = Color(0xFFE3EAE5),
    onSurfaceVariant = Color(0xFF3F4E45),
    error = Color(0xFFBA1A1A),
)

private val DarkColors = darkColorScheme(
    primary = CockpitGreenAccent,
    onPrimary = Color(0xFF052E16),
    primaryContainer = Color(0xFF1F4B2C),
    onPrimaryContainer = Color(0xFFD0F4DE),
    secondary = HunterOrange,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF5A2707),
    onSecondaryContainer = Color(0xFFFFE0C2),
    background = DarkForestBg,
    onBackground = Color(0xFFEAF2EC),
    surface = DarkForestSurface,
    onSurface = Color(0xFFEAF2EC),
    surfaceVariant = DarkForestSurfaceVariant,
    onSurfaceVariant = Color(0xFFB4C6BA),
    error = Color(0xFFEF4444),
    onError = Color.White,
)

@Composable
fun NasOstTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NasOstTypography,
        content = content,
    )
}
