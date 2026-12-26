package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage

private val RaastaLightColorScheme = lightColorScheme(
    primary = PrimaryBlue,
    onPrimary = PureWhite,
    primaryContainer = PrimaryBlueContainer,
    onPrimaryContainer = DeepNavy,
    secondary = SecondaryNavy,
    onSecondary = PureWhite,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = SuccessGreen,
    onTertiary = PureWhite,
    tertiaryContainer = SuccessContainerLight,
    onTertiaryContainer = SuccessContainerDark,
    background = LightBackground,
    onBackground = DarkTextPrimary,
    surface = PureWhite,
    onSurface = DarkTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = NeutralText,
    outline = LightOutline,
    outlineVariant = ColorTokens.SubtleLightOutline,
    error = CriticalRed,
    onError = PureWhite,
    errorContainer = CriticalContainerLight,
    onErrorContainer = CriticalContainerDark
)

private val RaastaDarkColorScheme = darkColorScheme(
    primary = PrimaryBlue,
    onPrimary = PureWhite,
    primaryContainer = PrimaryBlueDarkContainer,
    onPrimaryContainer = OnDarkPrimary,
    secondary = NavyElevated,
    onSecondary = OnDarkPrimary,
    secondaryContainer = SecondaryNavy,
    onSecondaryContainer = OnDarkPrimary,
    tertiary = SuccessGreen,
    onTertiary = DeepNavy,
    tertiaryContainer = SuccessContainerDark,
    onTertiaryContainer = SuccessContainerLight,
    background = DeepNavy,
    onBackground = OnDarkPrimary,
    surface = SecondaryNavy,
    onSurface = OnDarkPrimary,
    surfaceVariant = NavyElevated,
    onSurfaceVariant = OnDarkSecondary,
    outline = NavyBorder,
    outlineVariant = SecondaryNavy,
    error = CriticalRed,
    onError = PureWhite,
    errorContainer = CriticalContainerDark,
    onErrorContainer = CriticalContainerLight
)

private object ColorTokens {
    val SubtleLightOutline = androidx.compose.ui.graphics.Color(0xFFE5EAF2)
}

private val RaastaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.EN }

@Composable
fun RaastaSafeTheme(
    darkTheme: Boolean,
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RaastaDarkColorScheme else RaastaLightColorScheme
    val layoutDirection = if (language == AppLanguage.UR) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalAppLanguage provides language
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typographyFor(language),
            shapes = RaastaShapes,
            content = content
        )
    }
}

val currentLanguage: AppLanguage
    @Composable
    @ReadOnlyComposable
    get() = LocalAppLanguage.current
