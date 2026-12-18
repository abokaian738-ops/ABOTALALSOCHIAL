package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.parseColorHex
import java.io.File

val CairoFontFamily = FontFamily(
    Font(R.font.cairo, FontWeight.Normal),
    Font(R.font.cairo, FontWeight.Medium),
    Font(R.font.cairo, FontWeight.SemiBold),
    Font(R.font.cairo, FontWeight.Bold)
)

val TajawalFontFamily = FontFamily(
    Font(R.font.tajawal, FontWeight.Normal),
    Font(R.font.tajawal, FontWeight.Medium),
    Font(R.font.tajawal, FontWeight.SemiBold),
    Font(R.font.tajawal, FontWeight.Bold)
)

val AlmaraiFontFamily = FontFamily(
    Font(R.font.almarai, FontWeight.Normal),
    Font(R.font.almarai, FontWeight.Medium),
    Font(R.font.almarai, FontWeight.SemiBold),
    Font(R.font.almarai, FontWeight.Bold)
)

val PoppinsFontFamily = FontFamily(
    Font(R.font.poppins, FontWeight.Normal),
    Font(R.font.poppins_medium, FontWeight.Medium),
    Font(R.font.poppins_semibold, FontWeight.SemiBold),
    Font(R.font.poppins_bold, FontWeight.Bold)
)

fun resolveFontFamily(fontFamilyKey: String, customFontPath: String): FontFamily {
    if (fontFamilyKey == "custom" && customFontPath.isNotBlank()) {
        val file = File(customFontPath)
        if (file.exists() && file.canRead()) {
            val loaded = runCatching {
                FontFamily(
                    Font(file, FontWeight.Normal),
                    Font(file, FontWeight.Medium),
                    Font(file, FontWeight.SemiBold),
                    Font(file, FontWeight.Bold)
                )
            }.getOrNull()
            if (loaded != null) return loaded
        }
    }
    return when (fontFamilyKey.lowercase()) {
        "tajawal" -> TajawalFontFamily
        "almarai" -> AlmaraiFontFamily
        "poppins" -> PoppinsFontFamily
        else -> CairoFontFamily
    }
}

fun buildAppTypography(fontFamily: FontFamily): Typography = Typography(
    headlineLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 35.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 29.sp
    ),
    titleLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 25.sp
    ),
    titleMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 19.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = fontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)

val AppTypography = buildAppTypography(CairoFontFamily)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun AbotalalSocialTheme(
    darkTheme: Boolean = false,
    fontFamilyKey: String = "cairo",
    customFontPath: String = "",
    primaryColorHex: String = "#1565C0",
    secondaryColorHex: String = "#D32F2F",
    backgroundColorHex: String = "#F4F7FC",
    surfaceColorHex: String = "#FFFFFF",
    content: @Composable () -> Unit
) {
    val primary = remember(primaryColorHex) { parseColorHex(primaryColorHex, BrandBlue) }
    val secondary = remember(secondaryColorHex) { parseColorHex(secondaryColorHex, CrimsonRed) }
    val lightBg = remember(backgroundColorHex) { parseColorHex(backgroundColorHex, LightBackground) }
    val lightSurf = remember(surfaceColorHex) { parseColorHex(surfaceColorHex, LightSurface) }

    val fontFamily = remember(fontFamilyKey, customFontPath) {
        resolveFontFamily(fontFamilyKey, customFontPath)
    }
    val typography = remember(fontFamily) { buildAppTypography(fontFamily) }

    val colorScheme = remember(darkTheme, primary, secondary, lightBg, lightSurf) {
        if (darkTheme) {
            darkColorScheme(
                primary = primary,
                onPrimary = Color.White,
                primaryContainer = primary.copy(alpha = 0.22f),
                onPrimaryContainer = Color(0xFFDDE8FF),
                secondary = secondary,
                onSecondary = Color.White,
                secondaryContainer = secondary.copy(alpha = 0.24f),
                onSecondaryContainer = Color(0xFFFFDAD6),
                tertiary = EmeraldSuccess,
                onTertiary = Color.White,
                background = DarkBackground,
                onBackground = DarkOnSurface,
                surface = DarkSurface,
                onSurface = DarkOnSurface,
                surfaceVariant = DarkSurfaceVariant,
                onSurfaceVariant = DarkOnSurfaceMuted,
                outline = DarkOutline,
                outlineVariant = DarkOutline,
                error = CrimsonRed,
                onError = Color.White
            )
        } else {
            lightColorScheme(
                primary = primary,
                onPrimary = Color.White,
                primaryContainer = primary.copy(alpha = 0.13f),
                onPrimaryContainer = BrandBlueDeep,
                secondary = secondary,
                onSecondary = Color.White,
                secondaryContainer = secondary.copy(alpha = 0.12f),
                onSecondaryContainer = CrimsonRedDark,
                tertiary = EmeraldSuccess,
                onTertiary = Color.White,
                background = lightBg,
                onBackground = LightOnSurface,
                surface = lightSurf,
                onSurface = LightOnSurface,
                surfaceVariant = LightSurfaceVariant,
                onSurfaceVariant = LightOnSurfaceMuted,
                outline = LightOutline,
                outlineVariant = Color(0xFFE1E8F2),
                error = CrimsonRed,
                onError = Color.White
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = AppShapes,
        content = content
    )
}
