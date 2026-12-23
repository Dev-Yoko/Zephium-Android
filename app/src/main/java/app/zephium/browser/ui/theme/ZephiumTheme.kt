package app.zephium.browser.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.zephium.browser.data.SpaceTint
import app.zephium.browser.data.ThemeMode
import app.zephium.browser.data.ThemePresets

@Immutable
data class ZephiumColors(
    val isDark: Boolean,
    val canvas: Color,
    val page: Color,
    val chrome: Color,
    val surface: Color,
    val raised: Color,
    val float: Color,
    val text: Color,
    val labelSecondary: Color,
    val muted: Color,
    val faint: Color,
    val fill: Color,
    val fillHover: Color,
    val fillActive: Color,
    val fillStrong: Color,
    val border: Color,
    val borderStrong: Color,
    val lit: Color,
    val onLit: Color,
    val accent: Color,
    val onAccent: Color,
    val trackOn: Color,
    val danger: Color,
    val success: Color,
    val warning: Color,
    val info: Color,
    val skyPaper: Color,
    val skyCard: Color,
    val skyCardEdge: Color,
)

private fun blend(base: Color, overlay: Color, alpha: Float): Color = Color(
    red = base.red * (1f - alpha) + overlay.red * alpha,
    green = base.green * (1f - alpha) + overlay.green * alpha,
    blue = base.blue * (1f - alpha) + overlay.blue * alpha,
    alpha = 1f,
)

fun buildZephiumColors(
    isDark: Boolean,
    presetId: String,
    spaceTint: SpaceTint,
    isPrivate: Boolean = false,
): ZephiumColors {
    val preset = ThemePresets.byId(presetId)
    val baseBg = when {
        isPrivate -> Color(0xFF15131B)
        isDark -> Color(preset.dark.bg)
        else -> Color(preset.light.bg)
    }
    val baseGround = when {
        isPrivate -> Color(0xFF1A1722)
        isDark -> Color(preset.darkGround)
        else -> Color(preset.lightGround)
    }
    val baseFg = when {
        isPrivate -> Color(0xFFEEEAF7)
        isDark -> Color(preset.dark.fg)
        else -> Color(preset.light.fg)
    }

    val presetAccent = if (isDark) Color(preset.dark.accent) else Color(preset.light.accent)
    val accent = when {
        isPrivate -> Color(0xFFB3A4F2)
        spaceTint != SpaceTint.GRAPHITE -> Color(if (isDark) spaceTint.darkAccent else spaceTint.lightAccent)
        else -> presetAccent
    }
    val onAccent = when {
        isPrivate -> Color(0xFF1B1533)
        spaceTint != SpaceTint.GRAPHITE -> Color(if (isDark) spaceTint.darkOnAccent else spaceTint.lightOnAccent)
        isDark -> Color(0xFF161619)
        else -> Color(0xFFFFFFFF)
    }
    val trackOn = if (isPrivate) Color(0xFF7B68E0) else Color(spaceTint.darkTrackOn)

    return if (isDark || isPrivate) {
        ZephiumColors(
            isDark = true,
            canvas = baseBg,
            page = baseBg,
            chrome = baseGround,
            surface = blend(baseBg, Color.White, 0.055f),
            raised = blend(baseBg, Color.White, 0.085f),
            float = blend(baseBg, Color.White, 0.14f),
            text = baseFg,
            labelSecondary = baseFg.copy(alpha = 0.86f),
            muted = baseFg.copy(alpha = 0.68f),
            faint = baseFg.copy(alpha = 0.44f),
            fill = Color.White.copy(alpha = 0.06f),
            fillHover = Color.White.copy(alpha = 0.10f),
            fillActive = Color.White.copy(alpha = 0.13f),
            fillStrong = Color.White.copy(alpha = 0.22f),
            border = Color.White.copy(alpha = 0.08f),
            borderStrong = Color.White.copy(alpha = 0.15f),
            lit = Color(0xFFEDEDF0),
            onLit = Color(0xFF161619),
            accent = accent,
            onAccent = onAccent,
            trackOn = trackOn,
            danger = Color(0xFFEF8A8E),
            success = Color(0xFF7FCAA1),
            warning = Color(0xFFDCB977),
            info = Color(0xFF8FBCF7),
            skyPaper = Color(0xFF1A1D25),
            skyCard = Color(0xA30C1224),
            skyCardEdge = Color(0x28B0C4EE),
        )
    } else {
        ZephiumColors(
            isDark = false,
            canvas = baseBg,
            page = baseBg,
            chrome = baseGround,
            surface = Color(0xFFFFFFFF),
            raised = Color(0xFFFFFFFF),
            float = Color(0xFFFFFFFF),
            text = baseFg,
            labelSecondary = baseFg.copy(alpha = 0.78f),
            muted = baseFg.copy(alpha = 0.62f),
            faint = baseFg.copy(alpha = 0.42f),
            fill = Color(0xFF18181B).copy(alpha = 0.055f),
            fillHover = Color(0xFF18181B).copy(alpha = 0.085f),
            fillActive = Color(0xFF18181B).copy(alpha = 0.11f),
            fillStrong = Color(0xFF18181B).copy(alpha = 0.18f),
            border = Color(0xFF18181B).copy(alpha = 0.08f),
            borderStrong = Color(0xFF18181B).copy(alpha = 0.15f),
            lit = Color(0xFF222226),
            onLit = Color(0xFFFFFFFF),
            accent = accent,
            onAccent = onAccent,
            trackOn = trackOn,
            danger = Color(0xFFC0474F),
            success = Color(0xFF2F7F5A),
            warning = Color(0xFF8C6A2A),
            info = Color(0xFF2F6FD6),
            skyPaper = Color(0xFFF7F7F8),
            skyCard = Color(0xA8FFFFFF),
            skyCardEdge = Color(0xB3FFFFFF),
        )
    }
}

val LocalZephiumColors = staticCompositionLocalOf {
    buildZephiumColors(isDark = true, presetId = "zephium", spaceTint = SpaceTint.GRAPHITE)
}

private val ZephiumTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
    ),
)

private val ZephiumShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ZephiumTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    presetId: String = "zephium",
    spaceTint: SpaceTint = SpaceTint.GRAPHITE,
    isPrivate: Boolean = false,
    reduceMotion: Boolean = false,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when {
        isPrivate -> true
        themeMode == ThemeMode.DARK -> true
        themeMode == ThemeMode.LIGHT -> false
        else -> systemDark
    }
    val colors = buildZephiumColors(
        isDark = useDark,
        presetId = presetId,
        spaceTint = spaceTint,
        isPrivate = isPrivate,
    )

    val m3Scheme = if (colors.isDark) {
        darkColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            secondary = colors.labelSecondary,
            background = colors.canvas,
            onBackground = colors.text,
            surface = colors.surface,
            onSurface = colors.text,
            surfaceVariant = colors.raised,
            onSurfaceVariant = colors.muted,
            outline = colors.borderStrong,
            outlineVariant = colors.border,
            error = colors.danger,
        )
    } else {
        lightColorScheme(
            primary = colors.accent,
            onPrimary = colors.onAccent,
            secondary = colors.labelSecondary,
            background = colors.canvas,
            onBackground = colors.text,
            surface = colors.surface,
            onSurface = colors.text,
            surfaceVariant = colors.raised,
            onSurfaceVariant = colors.muted,
            outline = colors.borderStrong,
            outlineVariant = colors.border,
            error = colors.danger,
        )
    }

    CompositionLocalProvider(
        LocalZephiumColors provides colors,
        LocalReducedMotion provides reduceMotion,
    ) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = ZephiumTypography,
            shapes = ZephiumShapes,
            content = content,
        )
    }
}

object ZephiumTheme {
    val colors: ZephiumColors
        @Composable get() = LocalZephiumColors.current
}
