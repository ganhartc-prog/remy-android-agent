package ao.felismino.remy.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF10201D)
private val DeepTeal = Color(0xFF0E3B36)
private val Teal = Color(0xFF17665B)
private val Ivory = Color(0xFFF7F3EA)
private val Paper = Color(0xFFFFFCF5)
private val Amber = Color(0xFFD99A2B)
private val Coral = Color(0xFFC8553D)
private val SoftLine = Color(0xFFE3D9C8)

private val LightColors = lightColorScheme(
    primary = DeepTeal,
    onPrimary = Ivory,
    primaryContainer = Color(0xFFDCE9E2),
    onPrimaryContainer = Ink,
    secondary = Amber,
    onSecondary = Ink,
    secondaryContainer = Color(0xFFF3DFB8),
    onSecondaryContainer = Ink,
    tertiary = Coral,
    onTertiary = Color.White,
    background = Ivory,
    onBackground = Ink,
    surface = Paper,
    onSurface = Ink,
    surfaceVariant = Color(0xFFEEE6D8),
    onSurfaceVariant = Color(0xFF52615D),
    outline = SoftLine
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8FD0C2),
    onPrimary = Color(0xFF07302B),
    primaryContainer = DeepTeal,
    onPrimaryContainer = Ivory,
    secondary = Color(0xFFF0BE62),
    onSecondary = Ink,
    secondaryContainer = Color(0xFF594112),
    onSecondaryContainer = Color(0xFFFFE8BC),
    tertiary = Color(0xFFFFA08C),
    onTertiary = Color(0xFF4A160D),
    background = Color(0xFF0C1715),
    onBackground = Ivory,
    surface = Color(0xFF13211E),
    onSurface = Ivory,
    surfaceVariant = Color(0xFF20322E),
    onSurfaceVariant = Color(0xFFC4CFC9),
    outline = Color(0xFF3A4D47)
)

private val RemyTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 38.sp,
        lineHeight = 42.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    )
)

@Composable
fun RemyAgenteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = RemyTypography,
        content = content
    )
}
