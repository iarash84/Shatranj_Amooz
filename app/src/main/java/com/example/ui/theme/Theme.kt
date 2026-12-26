package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AppColorTheme

private fun buildLightScheme(theme: AppColorTheme): ColorScheme = when (theme) {
    AppColorTheme.EMERALD -> lightColorScheme(
        primary = Color(0xFF1A6E52),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFCEEADF),
        onPrimaryContainer = Color(0xFF073123),
        secondary = Color(0xFFC88A1E),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFBE7BD),
        onSecondaryContainer = Color(0xFF3E2602),
        tertiary = Color(0xFF216A99),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFCFE6F6),
        onTertiaryContainer = Color(0xFF092A40),
        error = BlunderRed,
        onError = Color.White,
        errorContainer = BlunderContainer,
        onErrorContainer = BlunderOnContainer,
        background = Color(0xFFE9EEE8),
        onBackground = Color(0xFF1A1D19),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF1A1D19),
        surfaceVariant = Color(0xFFDFE6DE),
        onSurfaceVariant = Color(0xFF4F574E),
        outline = Color(0xFFAAB8AC),
        outlineVariant = Color(0xFFC3CFC5)
    )

    AppColorTheme.ROYAL_BLUE -> lightColorScheme(
        primary = Color(0xFF1B5D9B),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFCFE3F8),
        onPrimaryContainer = Color(0xFF082746),
        secondary = Color(0xFF0B8C98),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFC8ECEF),
        onSecondaryContainer = Color(0xFF033236),
        tertiary = Color(0xFFC88A1E),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFFBE7BD),
        onTertiaryContainer = Color(0xFF3E2602),
        error = BlunderRed,
        onError = Color.White,
        errorContainer = BlunderContainer,
        onErrorContainer = BlunderOnContainer,
        background = Color(0xFFE4ECF4),
        onBackground = Color(0xFF141D26),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF141D26),
        surfaceVariant = Color(0xFFD8E3EF),
        onSurfaceVariant = Color(0xFF475668),
        outline = Color(0xFFA2B6CC),
        outlineVariant = Color(0xFFBCCCE0)
    )

    AppColorTheme.WARM_AMBER -> lightColorScheme(
        primary = Color(0xFFB06319),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF9E0C4),
        onPrimaryContainer = Color(0xFF3E1F03),
        secondary = Color(0xFF246F63),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFCBE8E2),
        onSecondaryContainer = Color(0xFF0A3029),
        tertiary = Color(0xFF705030),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFEBDBC8),
        onTertiaryContainer = Color(0xFF2E1C0B),
        error = BlunderRed,
        onError = Color.White,
        errorContainer = BlunderContainer,
        onErrorContainer = BlunderOnContainer,
        background = Color(0xFFEEE6D9),
        onBackground = Color(0xFF201912),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF201912),
        surfaceVariant = Color(0xFFE4D9C7),
        onSurfaceVariant = Color(0xFF5A4E3F),
        outline = Color(0xFFC0AF98),
        outlineVariant = Color(0xFFD4C5B0)
    )

    AppColorTheme.SOFT_ROSE -> lightColorScheme(
        primary = Color(0xFF93385A),
        onPrimary = Color.White,
        primaryContainer = Color(0xFFF6D2DF),
        onPrimaryContainer = Color(0xFF3D0E20),
        secondary = Color(0xFFC58230),
        onSecondary = Color.White,
        secondaryContainer = Color(0xFFFAE6CC),
        onSecondaryContainer = Color(0xFF402406),
        tertiary = Color(0xFF505FB5),
        onTertiary = Color.White,
        tertiaryContainer = Color(0xFFD8DDF7),
        onTertiaryContainer = Color(0xFF171F4A),
        error = BlunderRed,
        onError = Color.White,
        errorContainer = BlunderContainer,
        onErrorContainer = BlunderOnContainer,
        background = Color(0xFFEEE3E8),
        onBackground = Color(0xFF22161B),
        surface = Color(0xFFFFFFFF),
        onSurface = Color(0xFF22161B),
        surfaceVariant = Color(0xFFE4D3DA),
        onSurfaceVariant = Color(0xFF5D4850),
        outline = Color(0xFFC2A9B4),
        outlineVariant = Color(0xFFD5C1CA)
    )
}

private fun buildDarkScheme(theme: AppColorTheme): ColorScheme = when (theme) {
    AppColorTheme.EMERALD -> darkColorScheme(
        primary = EmeraldPrimaryDark,
        onPrimary = EmeraldOnPrimaryDark,
        primaryContainer = EmeraldContainerDark,
        onPrimaryContainer = EmeraldOnContainerDark,
        secondary = SaffronGoldDark,
        onSecondary = SaffronOnSecondaryDark,
        secondaryContainer = SaffronContainerDark,
        onSecondaryContainer = SaffronOnContainerDark,
        tertiary = SapphireContainer,
        onTertiary = SapphireOnContainer,
        error = BoardCheckGlow,
        onError = BlunderOnContainer,
        errorContainer = BlunderOnContainer,
        onErrorContainer = BlunderContainer,
        background = ObsidianBg,
        onBackground = OnObsidianLight,
        surface = ObsidianSurface,
        onSurface = OnObsidianLight,
        surfaceVariant = ObsidianSurfaceVariant,
        onSurfaceVariant = OnObsidianMuted,
        outline = ObsidianOutline,
        outlineVariant = ObsidianOutlineVariant
    )

    AppColorTheme.ROYAL_BLUE -> darkColorScheme(
        primary = Color(0xFF7CB7F0),
        onPrimary = Color(0xFF072B4E),
        primaryContainer = Color(0xFF13416E),
        onPrimaryContainer = Color(0xFFD6E8FA),
        secondary = Color(0xFF64D2DC),
        onSecondary = Color(0xFF04383D),
        secondaryContainer = Color(0xFF0E4F56),
        onSecondaryContainer = Color(0xFFD2F1F4),
        tertiary = SaffronGoldDark,
        onTertiary = SaffronOnSecondaryDark,
        error = BoardCheckGlow,
        onError = BlunderOnContainer,
        errorContainer = BlunderOnContainer,
        onErrorContainer = BlunderContainer,
        background = Color(0xFF11161E),
        onBackground = Color(0xFFECF1F8),
        surface = Color(0xFF18202B),
        onSurface = Color(0xFFECF1F8),
        surfaceVariant = Color(0xFF232E3D),
        onSurfaceVariant = Color(0xFFAEBACC),
        outline = Color(0xFF39475A),
        outlineVariant = Color(0xFF263140)
    )

    AppColorTheme.WARM_AMBER -> darkColorScheme(
        primary = Color(0xFFF0B167),
        onPrimary = Color(0xFF442303),
        primaryContainer = Color(0xFF64380A),
        onPrimaryContainer = Color(0xFFFCE8D0),
        secondary = Color(0xFF6FC7B8),
        onSecondary = Color(0xFF08352E),
        secondaryContainer = Color(0xFF145047),
        onSecondaryContainer = Color(0xFFD4EEE9),
        tertiary = SaffronGoldDark,
        onTertiary = SaffronOnSecondaryDark,
        error = BoardCheckGlow,
        onError = BlunderOnContainer,
        errorContainer = BlunderOnContainer,
        onErrorContainer = BlunderContainer,
        background = Color(0xFF181410),
        onBackground = Color(0xFFF5EFE6),
        surface = Color(0xFF221C16),
        onSurface = Color(0xFFF5EFE6),
        surfaceVariant = Color(0xFF302820),
        onSurfaceVariant = Color(0xFFC1B4A4),
        outline = Color(0xFF4B3F33),
        outlineVariant = Color(0xFF342B23)
    )

    AppColorTheme.SOFT_ROSE -> darkColorScheme(
        primary = Color(0xFFEC96B6),
        onPrimary = Color(0xFF441025),
        primaryContainer = Color(0xFF69223E),
        onPrimaryContainer = Color(0xFFF9DAE5),
        secondary = Color(0xFFF0BC78),
        onSecondary = Color(0xFF452908),
        secondaryContainer = Color(0xFF633E10),
        onSecondaryContainer = Color(0xFFFCECD7),
        tertiary = Color(0xFF9EA8E8),
        onTertiary = Color(0xFF1A2352),
        error = BoardCheckGlow,
        onError = BlunderOnContainer,
        errorContainer = BlunderOnContainer,
        onErrorContainer = BlunderContainer,
        background = Color(0xFF181215),
        onBackground = Color(0xFFF4EBF0),
        surface = Color(0xFF22191E),
        onSurface = Color(0xFFF4EBF0),
        surfaceVariant = Color(0xFF30242A),
        onSurfaceVariant = Color(0xFFC0ACB5),
        outline = Color(0xFF4C3A42),
        outlineVariant = Color(0xFF34272D)
    )
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ShatranjAmuzTheme(
    darkTheme: Boolean = false,
    colorTheme: AppColorTheme = AppColorTheme.EMERALD,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) buildDarkScheme(colorTheme) else buildLightScheme(colorTheme)
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
