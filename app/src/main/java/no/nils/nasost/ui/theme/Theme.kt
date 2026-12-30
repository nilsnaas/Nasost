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
val HunterOrange = Color(0xFFD97724)
val HunterOrangeLight = Color(0xFFF59E42)
val MossSurface = Color(0xFFF4F6F4)
val DarkForestBg = Color(0xFF0F1A14)
val DarkForestSurface = Color(0xFF18271F)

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
    primary = Color(0xFF8CD3AB),
    onPrimary = Color(0xFF082417),
    primaryContainer = ForestGreenLight,
    onPrimaryContainer = Color(0xFFD0E8D9),
    secondary = HunterOrangeLight,
    onSecondary = Color(0xFF381A00),
    secondaryContainer = Color(0xFF6B380B),
    onSecondaryContainer = Color(0xFFFFE0C2),
    background = DarkForestBg,
    onBackground = Color(0xFFE4ECE7),
    surface = DarkForestSurface,
    onSurface = Color(0xFFE4ECE7),
    surfaceVariant = Color(0xFF24382D),
    onSurfaceVariant = Color(0xFFB6C7BD),
    error = Color(0xFFFFB4AB),
)

@Composable
fun NasOstTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NasOstTypography,
        content = content,
    )
}
