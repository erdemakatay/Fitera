package com.fitera.app.ui.theme

import androidx.compose.ui.graphics.Color

// Değerler ve kaynakları: docs/design/color-system.md §3–§5.
// Ham Color(..) yalnızca bu dosyada yazılır; composable'lar MaterialTheme.colorScheme / MaterialTheme.fitera kullanır.

// ── ONYX (koyu · varsayılan) — ölçüldü ──
val OnyxBackground      = Color(0xFF0B0B0C)
val OnyxNavBar          = Color(0xFF141416)
val OnyxCard            = Color(0xFF151517)
val OnyxDivider         = Color(0xFF1E1E21)
val OnyxRaised          = Color(0xFF232326)
val OnyxOutline         = Color(0xFF2A2A2E)
val OnyxTextPrimary     = Color(0xFFF5F4F0)
val OnyxTextSecondary   = Color(0xFF8F8D88)
val OnyxTextTertiary    = Color(0xFF7A7873)
val OnyxAccent          = Color(0xFFD9C49E)
val OnyxAccentContainer = Color(0xFF26231F)
val OnyxAccentContainerStart = Color(0xFF1D1B19) // koç notu kartı degradesinin başlangıcı
val OnyxFabStart        = Color(0xFFE6D6B6)
val OnyxFabEnd          = Color(0xFFD7C198)

// ── GRAFIT (koyu) — zemin/vurgu/metin ölçüldü, diğerleri türetilen (F/13) ──
val GrafitBackground      = Color(0xFF0D0F12)
val GrafitNavBar          = Color(0xFF16181B) // türetilen
val GrafitCard            = Color(0xFF171A1D) // türetilen
val GrafitDivider         = Color(0xFF202227) // türetilen
val GrafitRaised          = Color(0xFF25272C) // türetilen
val GrafitOutline         = Color(0xFF2C2E34) // türetilen
val GrafitTextPrimary     = Color(0xFFF1F4F7)
val GrafitTextSecondary   = Color(0xFF8A8F96) // türetilen
val GrafitTextTertiary    = Color(0xFF757A80) // türetilen
val GrafitAccent          = Color(0xFFAFC3D6)
val GrafitAccentContainer = Color(0xFF1C2228) // türetilen

// ── ADAÇAYI (koyu) — zemin/vurgu/metin ölçüldü, diğerleri türetilen (F/13) ──
val AdacayiBackground      = Color(0xFF0B0E0C)
val AdacayiNavBar          = Color(0xFF141715) // türetilen
val AdacayiCard            = Color(0xFF151817) // türetilen
val AdacayiDivider         = Color(0xFF1E2121) // türetilen
val AdacayiRaised          = Color(0xFF232626) // türetilen
val AdacayiOutline         = Color(0xFF2A2D2E) // türetilen
val AdacayiTextPrimary     = Color(0xFFF1F4EF)
val AdacayiTextSecondary   = Color(0xFF8C918B) // türetilen
val AdacayiTextTertiary    = Color(0xFF777C76) // türetilen
val AdacayiAccent          = Color(0xFFB4C9A8)
val AdacayiAccentContainer = Color(0xFF1B2219) // türetilen

// ── KUM (açık) — ölçüldü, işaretliler türetilen (F/13) ──
val KumBackground      = Color(0xFFF3F1EC)
val KumNavBar          = Color(0xFFFFFFFF) // türetilen
val KumCard            = Color(0xFFFFFFFF)
val KumDivider         = Color(0xFFE5E2DE)
val KumRaised          = Color(0xFFE9E6E0) // türetilen
val KumOutline         = Color(0xFFE5E2DE)
val KumTextPrimary     = Color(0xFF151413)
val KumTextSecondary   = Color(0xFF6B6760)
val KumTextTertiary    = Color(0xFF9D9B98)
val KumAccent          = Color(0xFF8A6A33)
val KumAccentContainer = Color(0xFFF1E9DA) // türetilen
val KumActivity        = Color(0xFFC75A2E) // türetilen
val KumActiveCoral     = Color(0xFFB5461F) // türetilen
val KumStreakContainer = Color(0xFFFBE9E2) // türetilen
val KumNutrition       = Color(0xFF2F8A4B) // türetilen
val KumSleep           = Color(0xFF7350C6) // türetilen
val KumWater           = Color(0xFF0683B0) // türetilen

// ── ANLAMSAL (koyu temalarda ortak) — ölçüldü ──
val Activity         = Color(0xFFFF8F6B)
val ActiveCoral      = Color(0xFFFF9C7D)
val StreakContainer  = Color(0xFF362521)
val Nutrition        = Color(0xFF7BE08F)
val Success          = Color(0xFF7FE09A)
val Sleep            = Color(0xFFA9A4FF)
val Water            = Color(0xFF7FDAFF)
val MacroProtein     = Color(0xFF7DB8FF)
val MacroProteinBar  = Color(0xFF74AEFF)
val MacroCarb        = Color(0xFFFFC27F)
val MacroCarbBar     = Color(0xFFFFB168)
val MacroFat         = Color(0xFFFF9DB0)
val MacroFatBar      = Color(0xFFFF7893)
val MuscleHighlight  = Color(0xFFE6484D) // yaklaşık

// ── HATA — türetilen (M3 baseline) ──
val DarkError    = Color(0xFFFFB4AB)
val DarkOnError  = Color(0xFF690005)
val LightError   = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)
