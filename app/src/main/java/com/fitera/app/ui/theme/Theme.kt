package com.fitera.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.fitera.app.data.model.AppTheme

// Eşleme: docs/design/color-system.md §4 ve §6.

private const val CoachNoteStartShare = 0.35f

private data class ModulePalette(
    val activity: Color, val activeCoral: Color, val streakContainer: Color,
    val nutrition: Color, val sleep: Color, val water: Color,
)

private val DarkModules = ModulePalette(Activity, ActiveCoral, StreakContainer, Nutrition, Sleep, Water)
private val KumModules =
    ModulePalette(KumActivity, KumActiveCoral, KumStreakContainer, KumNutrition, KumSleep, KumWater)

/** Bir temanın ham rolleri. ColorScheme ve genişletilmiş renkler buradan üretilir. */
private data class Palette(
    val background: Color, val navBar: Color, val card: Color, val divider: Color,
    val raised: Color, val outline: Color, val textPrimary: Color, val textSecondary: Color,
    val textTertiary: Color, val accent: Color, val accentContainer: Color,
    val fabStart: Color, val fabEnd: Color,
    val coachNoteStart: Color = lerp(card, accentContainer, CoachNoteStartShare),
    val modules: ModulePalette = DarkModules,
)

private val OnyxPalette = Palette(OnyxBackground, OnyxNavBar, OnyxCard, OnyxDivider, OnyxRaised, OnyxOutline,
    OnyxTextPrimary, OnyxTextSecondary, OnyxTextTertiary, OnyxAccent, OnyxAccentContainer, OnyxFabStart, OnyxFabEnd,
    coachNoteStart = OnyxAccentContainerStart)
private val GrafitPalette = Palette(GrafitBackground, GrafitNavBar, GrafitCard, GrafitDivider, GrafitRaised, GrafitOutline,
    GrafitTextPrimary, GrafitTextSecondary, GrafitTextTertiary, GrafitAccent, GrafitAccentContainer, GrafitAccent, GrafitAccent)
private val AdacayiPalette = Palette(AdacayiBackground, AdacayiNavBar, AdacayiCard, AdacayiDivider, AdacayiRaised, AdacayiOutline,
    AdacayiTextPrimary, AdacayiTextSecondary, AdacayiTextTertiary, AdacayiAccent, AdacayiAccentContainer, AdacayiAccent, AdacayiAccent)
private val KumPalette = Palette(KumBackground, KumNavBar, KumCard, KumDivider, KumRaised, KumOutline,
    KumTextPrimary, KumTextSecondary, KumTextTertiary, KumAccent, KumAccentContainer, KumAccent, KumAccent,
    modules = KumModules)

private fun Palette.toColorScheme(dark: Boolean): ColorScheme {
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent, onPrimary = if (dark) background else Color.White,
        primaryContainer = accentContainer, onPrimaryContainer = accent,
        secondary = textPrimary, onSecondary = background,
        secondaryContainer = outline, onSecondaryContainer = textPrimary,
        tertiary = modules.activeCoral, onTertiary = background,
        background = background, onBackground = textPrimary,
        surface = background, onSurface = textPrimary,
        surfaceVariant = raised, onSurfaceVariant = textSecondary,
        surfaceContainerLowest = background, surfaceContainerLow = navBar,
        surfaceContainer = card, surfaceContainerHigh = divider, surfaceContainerHighest = raised,
        outline = outline, outlineVariant = divider,
        inverseSurface = textPrimary, inverseOnSurface = background, inversePrimary = accent,
        error = if (dark) DarkError else LightError, onError = if (dark) DarkOnError else LightOnError,
    )
}

// ── Genişletilmiş renkler (M3 dışı) ──
@Immutable
data class FiteraExtendedColors(
    val textTertiary: Color,
    val fabGradientStart: Color, val fabGradientEnd: Color,
    val coachNoteStart: Color,
    val activity: Color, val activeCoral: Color, val streakContainer: Color,
    val nutrition: Color, val success: Color, val sleep: Color, val water: Color,
    val macroProtein: Color, val macroProteinBar: Color,
    val macroCarb: Color, val macroCarbBar: Color,
    val macroFat: Color, val macroFatBar: Color,
    val muscleHighlight: Color,
)

private fun Palette.toExtended() = FiteraExtendedColors(
    textTertiary = textTertiary, fabGradientStart = fabStart, fabGradientEnd = fabEnd,
    coachNoteStart = coachNoteStart,
    activity = modules.activity, activeCoral = modules.activeCoral, streakContainer = modules.streakContainer,
    nutrition = modules.nutrition, sleep = modules.sleep, water = modules.water,
    // TODO(F/13): Kum için başarı, makro ve kas vurgusu renkleri tasarımda yok; geçici olarak koyu değerler.
    success = Success,
    macroProtein = MacroProtein, macroProteinBar = MacroProteinBar,
    macroCarb = MacroCarb, macroCarbBar = MacroCarbBar,
    macroFat = MacroFat, macroFatBar = MacroFatBar,
    muscleHighlight = MuscleHighlight,
)

private fun AppTheme.palette() = when (this) {
    AppTheme.ONYX -> OnyxPalette
    AppTheme.GRAFIT -> GrafitPalette
    AppTheme.ADACAYI -> AdacayiPalette
    AppTheme.KUM -> KumPalette
}

val LocalFiteraColors = staticCompositionLocalOf { OnyxPalette.toExtended() }

@Composable
fun FiteraTheme(
    appTheme: AppTheme = AppTheme.Default,
    content: @Composable () -> Unit,
) {
    val palette = appTheme.palette()
    val colorScheme = remember(appTheme) { palette.toColorScheme(appTheme.isDark) }
    val extendedColors = remember(appTheme) { palette.toExtended() }
    CompositionLocalProvider(
        LocalFiteraColors provides extendedColors,
        LocalFiteraTypography provides FiteraBrandTypography,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FiteraTypography,
            content = content,
        )
    }
}

/** Kısa erişim: `MaterialTheme.fitera.activity` gibi. */
val MaterialTheme.fitera: FiteraExtendedColors
    @Composable get() = LocalFiteraColors.current
