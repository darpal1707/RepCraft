package com.repcraft.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.talktofit.exerciseplayer.ExerciseBackdrop
import app.talktofit.exerciseplayer.ExerciseTheme
import com.repcraft.app.model.BodyPart
import com.repcraft.app.model.StageBackdropMode
import com.repcraft.app.model.ThemeMode

private val FallbackLightColorScheme = lightColorScheme(
    primary = Color(0xFF006B5B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF9DF2DC),
    onPrimaryContainer = Color(0xFF00201A),
    secondary = Color(0xFF4A635D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFCDE8E0),
    onSecondaryContainer = Color(0xFF06201B),
    tertiary = Color(0xFFB8432E),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFFFDAD3),
    onTertiaryContainer = Color(0xFF3E0500),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5FBF7),
    onBackground = Color(0xFF171D1B),
    surface = Color(0xFFF5FBF7),
    onSurface = Color(0xFF171D1B),
    surfaceVariant = Color(0xFFDAE5E0),
    onSurfaceVariant = Color(0xFF3F4945),
    outline = Color(0xFF6F7975),
    outlineVariant = Color(0xFFBEC9C4),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEFF5F1),
    surfaceContainer = Color(0xFFE9EFEC),
    surfaceContainerHigh = Color(0xFFE3EAE6),
    surfaceContainerHighest = Color(0xFFDDE4E0),
)

private val FallbackDarkColorScheme = darkColorScheme(
    primary = Color(0xFF81D5C0),
    onPrimary = Color(0xFF00382F),
    primaryContainer = Color(0xFF005144),
    onPrimaryContainer = Color(0xFF9DF2DC),
    secondary = Color(0xFFB1CCC4),
    onSecondary = Color(0xFF1D352F),
    secondaryContainer = Color(0xFF334B45),
    onSecondaryContainer = Color(0xFFCDE8E0),
    tertiary = Color(0xFFFFB4A6),
    onTertiary = Color(0xFF651003),
    tertiaryContainer = Color(0xFF922A19),
    onTertiaryContainer = Color(0xFFFFDAD3),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E1513),
    onBackground = Color(0xFFDDE4E0),
    surface = Color(0xFF0E1513),
    onSurface = Color(0xFFDDE4E0),
    surfaceVariant = Color(0xFF3F4945),
    onSurfaceVariant = Color(0xFFBEC9C4),
    outline = Color(0xFF89938F),
    outlineVariant = Color(0xFF3F4945),
    surfaceContainerLowest = Color(0xFF090F0E),
    surfaceContainerLow = Color(0xFF161D1B),
    surfaceContainer = Color(0xFF1B211F),
    surfaceContainerHigh = Color(0xFF252C29),
    surfaceContainerHighest = Color(0xFF303734),
)

private val RepCraftShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

private val RepCraftTypography = Typography(
    displaySmall = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.8).sp,
    ),
    headlineLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp,
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp,
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.5.sp,
        lineHeight = 18.sp,
        fontFeatureSettings = "tnum",
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontFeatureSettings = "tnum",
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 10.5.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
        fontFeatureSettings = "tnum",
    ),
)

@Composable
fun RepCraftTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    useDynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val context = LocalContext.current
    val colorScheme = when {
        useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> FallbackDarkColorScheme
        else -> FallbackLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = RepCraftShapes,
        typography = RepCraftTypography,
        content = content,
    )
}

data class BodyPartColors(
    val container: Color,
    val onContainer: Color,
    val badge: Color,
    val accent: Color,
)

/**
 * Harmonizes each body part's distinct athletic hue into the active Material You palette
 * so tiles are instantly scannable while staying cohesive with the user's wallpaper colors.
 */
@Composable
fun bodyPartColors(part: BodyPart): BodyPartColors {
    val cs = MaterialTheme.colorScheme
    val isDark = cs.background.red < 0.25f
    val seed = when (part) {
        BodyPart.CHEST -> Color(0xFFE05D44)
        BodyPart.BACK -> Color(0xFF2B7CE9)
        BodyPart.SHOULDERS -> Color(0xFF8C52E0)
        BodyPart.ARMS -> Color(0xFFE08B2B)
        BodyPart.CORE -> Color(0xFF159B76)
        BodyPart.GLUTES -> Color(0xFFD94B8A)
        BodyPart.LEGS -> Color(0xFF248DA8)
    }
    val harmonizedAccent = lerp(seed, cs.primary, 0.28f)
    val container = if (isDark) {
        lerp(cs.surfaceContainerHigh, harmonizedAccent, 0.22f)
    } else {
        lerp(cs.surfaceContainerLowest, harmonizedAccent, 0.14f)
    }
    val badge = if (isDark) {
        lerp(cs.surfaceContainerHighest, harmonizedAccent, 0.36f)
    } else {
        lerp(Color.White, harmonizedAccent, 0.24f)
    }
    val onContainer = if (isDark) {
        lerp(cs.onSurface, Color.White, 0.2f)
    } else {
        lerp(cs.onSurface, harmonizedAccent, 0.22f)
    }
    return BodyPartColors(
        container = container,
        onContainer = onContainer,
        badge = badge,
        accent = harmonizedAccent,
    )
}

/** Converts a Material You [ColorScheme] into a cohesive 3D studio radial backdrop and rim light. */
fun ColorScheme.toDynamicExerciseBackdrop(isDark: Boolean): ExerciseBackdrop {
    val halo = if (isDark) {
        lerp(surfaceContainerHighest, primary, 0.22f)
    } else {
        lerp(Color.White, primaryContainer, 0.18f)
    }
    val middle = if (isDark) {
        lerp(surfaceContainer, primary, 0.10f)
    } else {
        lerp(surfaceContainerLow, primaryContainer, 0.28f)
    }
    val edge = if (isDark) {
        background
    } else {
        surface
    }
    val rim = if (isDark) {
        lerp(primary, Color.White, 0.35f)
    } else {
        lerp(primary, Color.White, 0.45f)
    }
    val body = if (isDark) {
        lerp(Color(0xFFC9D4DF), primary, 0.08f)
    } else {
        lerp(Color(0xFFC8D3DF), primary, 0.06f)
    }
    return ExerciseBackdrop(
        halo = halo.toRgb24(),
        middle = middle.toRgb24(),
        edge = edge.toRgb24(),
        rim = rim.toRgb24(),
        body = body.toRgb24(),
    )
}

fun StageBackdropMode.resolveBackdrop(colorScheme: ColorScheme, isDark: Boolean): ExerciseBackdrop = when (this) {
    StageBackdropMode.MATERIAL_YOU -> colorScheme.toDynamicExerciseBackdrop(isDark)
    StageBackdropMode.SOFT_BLUE -> ExerciseTheme.SOFT_BLUE.toBackdrop()
    StageBackdropMode.SOFT_PINK -> ExerciseTheme.SOFT_PINK.toBackdrop()
    StageBackdropMode.SILVER -> ExerciseTheme.SILVER.toBackdrop()
    StageBackdropMode.DARK -> ExerciseTheme.DARK.toBackdrop()
    StageBackdropMode.DARKEST -> ExerciseTheme.DARKEST.toBackdrop()
}

fun StageBackdropMode.isLightStage(isDarkTheme: Boolean): Boolean = when (this) {
    StageBackdropMode.MATERIAL_YOU -> !isDarkTheme
    StageBackdropMode.SOFT_BLUE, StageBackdropMode.SOFT_PINK, StageBackdropMode.SILVER -> true
    StageBackdropMode.DARK, StageBackdropMode.DARKEST -> false
}

fun StageBackdropMode.edgeColor(colorScheme: ColorScheme, isDark: Boolean): Color {
    val rgb = resolveBackdrop(colorScheme, isDark).edge
    return Color(0xFF000000.toInt() or rgb)
}

/** High-contrast athletic muscle highlight color harmonized with the active Material You palette. */
fun ColorScheme.muscleHighlightColor(): Color {
    val athleticCoral = Color(0xFFFF5247)
    return lerp(athleticCoral, tertiary, 0.25f)
}

private fun Color.toRgb24(): Int = toArgb() and 0x00FFFFFF
