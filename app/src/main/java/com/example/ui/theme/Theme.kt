package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

val LocalFontScale = compositionLocalOf { 1.0f }
val LocalAnimationsEnabled = compositionLocalOf { true }

private val CodeToDarkColorScheme = darkColorScheme(
    primary = CodeToPrimaryBlue,
    onPrimary = CodeToMainText,
    primaryContainer = CodeToSurfaceSecondary,
    onPrimaryContainer = CodeToMainText,
    secondary = CodeToSecondaryPurple,
    onSecondary = CodeToMainText,
    secondaryContainer = CodeToSurfaceElevated,
    onSecondaryContainer = CodeToMainText,
    tertiary = CodeToAccentMint,
    onTertiary = CodeToBackground,
    background = CodeToBackground,
    onBackground = CodeToMainText,
    surface = CodeToSurface,
    onSurface = CodeToMainText,
    surfaceVariant = CodeToSurfaceSecondary,
    onSurfaceVariant = CodeToSecondaryText,
    outline = CodeToBorder,
    error = CodeToError,
    onError = CodeToMainText,
)

val CodeToShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CodeToTheme(
    fontScale: Float = 1.0f,
    animationsEnabled: Boolean = true,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalFontScale provides fontScale,
        LocalAnimationsEnabled provides animationsEnabled,
    ) {
        MaterialTheme(
            colorScheme = CodeToDarkColorScheme,
            typography = createCodeToTypography(fontScale),
            shapes = CodeToShapes,
            content = content,
        )
    }
}
