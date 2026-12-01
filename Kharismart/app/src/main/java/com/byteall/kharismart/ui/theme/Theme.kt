package com.byteall.kharismart.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val KharisLightColorScheme =
        lightColorScheme(
                primary = KharisGreen,
                onPrimary = Color.White,
                primaryContainer = KharisGreenContainer,
                onPrimaryContainer = KharisOnGreenContainer,
                secondary = KharisCyanStart,
                onSecondary = Color.White,
                secondaryContainer = KharisCyanSoft,
                onSecondaryContainer = KharisCyanDark,
                tertiary = KharisGold,
                onTertiary = Color.White,
                tertiaryContainer = KharisGoldBadgeBg,
                onTertiaryContainer = KharisGoldBadgeText,
                error = KharisRed,
                onError = Color.White,
                errorContainer = KharisRedContainer,
                onErrorContainer = KharisOnRedContainer,
                background = KharisBackground,
                onBackground = KharisTextPrimary,
                surface = KharisSurface,
                onSurface = KharisTextPrimary,
                surfaceVariant = KharisSurfaceVariant,
                onSurfaceVariant = KharisTextSecondary,
                outline = KharisBorder,
                outlineVariant = KharisBorder
        )

@Composable
fun KharismartTheme(
        @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = false,
        content: @Composable () -> Unit
) {
    // Locked to Figma Light Mode on all devices
    MaterialTheme(colorScheme = KharisLightColorScheme, typography = Typography, content = content)
}
