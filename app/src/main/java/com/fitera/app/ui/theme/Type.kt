package com.fitera.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.fitera.app.R

// Değerler: docs/design/typography-system.md §2–§4 (ölçümler ±2 sp tahmini, F/12).

// Arayüz fontu: Inter 4.1 (rsms/inter, OFL 1.1, lisans: assets/licenses/inter_OFL.txt).
// Sabit kalınlık dosyaları kullanılır; değişken fontun kalınlık ekseni minSdk 24'te ayarlanamaz.
// Slotların kullandığı kalınlıklar: Light (başlık, metrik), Regular (gövde), Medium (title, label), SemiBold (buton).
val FiteraSans: FontFamily = FontFamily(
    Font(R.font.inter_light, FontWeight.Light),
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)

// Marka display fontu: Archivo Expanded Black Italic (OFL 1.1, lisans: assets/licenses/archivo_OFL.txt).
// Değişken Archivo-Italic[wdth,wght] dosyasından wdth=125, wght=900 sabit kesimi. Yalnızca bu kesim var;
// display stilleri hep Black + Italic olduğu için başka ağırlık eklenmedi.
val FiteraDisplay: FontFamily = FontFamily(
    Font(R.font.archivo_expanded_black_italic, FontWeight.Black, FontStyle.Italic),
)

private fun sans(weight: FontWeight, size: Int, line: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = FiteraSans, fontWeight = weight,
    fontSize = size.sp, lineHeight = line.sp, letterSpacing = tracking.sp,
)

val FiteraTypography = Typography(
    displayLarge   = sans(FontWeight.Light, 64, 68, -1.0),
    displayMedium  = sans(FontWeight.Light, 52, 56, -0.75),
    displaySmall   = sans(FontWeight.Light, 40, 44, -0.5),
    headlineLarge  = sans(FontWeight.Light, 34, 40, -0.5),
    headlineMedium = sans(FontWeight.Light, 30, 36, -0.25),
    headlineSmall  = sans(FontWeight.Light, 26, 32, -0.25),
    titleLarge     = sans(FontWeight.Medium, 20, 26),
    titleMedium    = sans(FontWeight.Medium, 16, 22),
    titleSmall     = sans(FontWeight.Medium, 14, 20),
    bodyLarge      = sans(FontWeight.Normal, 16, 24),
    bodyMedium     = sans(FontWeight.Normal, 14, 20),
    bodySmall      = sans(FontWeight.Normal, 12, 16),
    labelLarge     = sans(FontWeight.SemiBold, 15, 20),
    labelMedium    = sans(FontWeight.Medium, 12, 16, 0.1),
    labelSmall     = sans(FontWeight.Medium, 11, 14, 1.5),
)


@Immutable
data class FiteraExtendedTypography(
    val brandHero: TextStyle,
    val brandHeadline: TextStyle,
    val brandButton: TextStyle,
)

private fun display(size: Int, line: Int) = TextStyle(
    fontFamily = FiteraDisplay, fontWeight = FontWeight.Black, fontStyle = FontStyle.Italic,
    fontSize = size.sp, lineHeight = line.sp,
)

val FiteraBrandTypography = FiteraExtendedTypography(
    brandHero = display(30, 34),
    brandHeadline = display(24, 26),
    brandButton = display(15, 20),
)

val LocalFiteraTypography = staticCompositionLocalOf { FiteraBrandTypography }

val MaterialTheme.fiteraType: FiteraExtendedTypography
    @Composable get() = LocalFiteraTypography.current
