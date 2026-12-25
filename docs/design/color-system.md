# Fitera — Renk Sistemi

> Fitera'nın renk paleti için **tek doğruluk kaynağıdır**. Değerler, tasarım PDF'indeki (`Fitera-Ekranlar.pdf`, 24 ekran) görüntülerden **piksel örneklenerek** ölçüldü. Her değerin yanında kaynağı yazar:
> - `ölçüldü (ekran N)`: Tasarımdan birebir okundu.
> - `ölçüldü (ana sayfa görseli)`: Kullanıcının 25.12.2026'da gönderdiği ana sayfa görselinden okundu (bkz. `decisions.md` → "Ana sayfa").
> - `türetilen`: Tasarımda karşılığı yok. Ölçülen değerlerden aynı oranla üretildi ya da Material 3 baseline'dan alındı. **Tasarım kaynağıyla (Figma vb.) doğrulanmalı** (`decisions.md` → F/13).

---

## 1. Temel kural

> Hiçbir `@Composable` içinde ham `Color(0xFF..)` yazılmaz. Renkler her zaman `MaterialTheme.colorScheme.<slot>` ya da Fitera'ya özel renkler için `MaterialTheme.fitera.<slot>` üzerinden okunur.

Ham `Color(..)` tanımı **yalnızca** `ui/theme/Color.kt` içinde, sabit tanımlarken kullanılır. Modül renkleri (aktivite, beslenme, uyku, su), makro renkleri ve kas vurgusu da bu kurala tabidir.

---

## 2. Temalar

Uygulamada **4 tema** vardır. Kullanıcı ilk kurulumda seçer, Profil → Tema'dan değiştirir. Sistem temasını takip etme seçeneği **yoktur** (`decisions.md` → Tema).

| Tema | Tür | Kimlik | Ölçülen dayanak |
|---|---|---|---|
| **Onyx** (varsayılan) | Koyu | Şampanya vurgu | Ekran 1–23'ün tamamı |
| **Grafit** | Koyu | Soğuk mavi-gri, teknik | Yalnızca tema seçimindeki renk örneği (ekran 7) |
| **Adaçayı** | Koyu | Yumuşak yeşil, doğal | Yalnızca tema seçimindeki renk örneği (ekran 7) |
| **Kum** | Açık | Bronz vurgu, gündüz | Tema seçim ekranı (ekran 24) |

```kotlin
// data/model/AppTheme.kt — DataStore'da saklanır ve profile senkronlanır; bu yüzden ui/theme'de değil data/model'de
enum class AppTheme(val isDark: Boolean) { ONYX(true), GRAFIT(true), ADACAYI(true), KUM(false) }
```

---

## 3. Tasarım rolleri ve ölçülen değerler

### 3.1 Nötr ve vurgu rolleri

| Rol | Onyx | Grafit | Adaçayı | Kum |
|---|---|---|---|---|
| Zemin | `#0B0B0C` ölçüldü (8) | `#0D0F12` ölçüldü (7) | `#0B0E0C` ölçüldü (7) | `#F3F1EC` ölçüldü (24) |
| Alt menü zemini | `#141416` ölçüldü (8) | `#16181B` türetilen | `#141715` türetilen | `#FFFFFF` türetilen |
| Kart | `#151517` ölçüldü (8) | `#171A1D` türetilen | `#151817` türetilen | `#FFFFFF` ölçüldü (24) |
| Ayraç | `#1E1E21` ölçüldü (9) | `#202227` türetilen | `#1E2121` türetilen | `#E5E2DE` ölçüldü (24) |
| Yükseltilmiş yüzey / ilerleme izi | `#232326` ölçüldü (8) | `#25272C` türetilen | `#232626` türetilen | `#E9E6E0` türetilen |
| Kenarlık (kart, çip, segment seçili) | `#2A2A2E` ölçüldü (8) | `#2C2E34` türetilen | `#2A2D2E` türetilen | `#E5E2DE` ölçüldü (24) |
| Birincil metin | `#F5F4F0` ölçüldü (8) | `#F1F4F7` ölçüldü (7) | `#F1F4EF` ölçüldü (7) | `#151413` ölçüldü (24) |
| İkincil metin | `#8F8D88` ölçüldü (8) | `#8A8F96` türetilen | `#8C918B` türetilen | `#6B6760` ölçüldü (24) |
| Üçüncül metin | `#7A7873` ölçüldü (8) | `#757A80` türetilen | `#777C76` türetilen | `#9D9B98` ölçüldü (24) |
| **Vurgu** | `#D9C49E` şampanya, ölçüldü (7, 8, 9) | `#AFC3D6` ölçüldü (7) | `#B4C9A8` ölçüldü (7) | `#8A6A33` bronz, ölçüldü (24) |
| Birincil buton (CTA) zemini | `#F5F4F0` ölçüldü (8) | `#F1F4F7` türetilen | `#F1F4EF` türetilen | `#151413` ölçüldü (24) |
| Birincil buton metni | `#0B0B0C` ölçüldü (8) | `#0D0F12` türetilen | `#0B0E0C` türetilen | `#F3F1EC` türetilen |
| Koç notu kartı zemini (vurgu tonlu) | `#1D1B19` → `#26231F` degrade, ölçüldü (8) | degrade → `#1C2228` türetilen | degrade → `#1B2219` türetilen | degrade → `#F1E9DA` türetilen |
| AI butonu (orta FAB) | Düz vurgu rengi, ölçüldü (ana sayfa görseli). PDF ekran 8'de `#E6D6B6` → `#D7C198` degradeydi | vurgu | vurgu | vurgu |

> **Alt menü:** Pasif sekmenin simgesi ve etiketi **ikincil metin** rengindedir (ana sayfa görseli). PDF ekran 8'de üçüncül metin rengindeydi.

> **Not:** Birincil butonlar ("Haydi başlayalım", "Devam et", "Programı kaydet") **vurgu renginde değildir**. Koyu temalarda açık krem, Kum'da koyu renktedir, yani birincil metin rengiyle aynı tondadır. Vurgu rengi seçim (radio, checkbox, seçili çip kenarı), etiket ("Koçundan not", "AI ile oluşturuldu"), ilerleme çubuğu ve AI butonunda kullanılır.

### 3.2 Anlamsal renkler (koyu temalarda ortak)

| Rol | Değer | Kaynak | Kullanım |
|---|---|---|---|
| Aktivite | `#FF8F6B` | ölçüldü (ana sayfa görseli); PDF ekran 8'de `#FFA083` | Aktivite kartı, adım çubuğu |
| Aktif/bugün (mercan) | `#FF9C7D` | ölçüldü (8, 9) | "Bugün" antrenman satırı, oynat butonu, seri rozeti metni |
| Seri rozeti zemini | `#362521` | ölçüldü (8) | "12 gün seri" |
| Beslenme | `#7BE08F` | ölçüldü (ana sayfa görseli); PDF ekran 8'de `#88E29E` | Beslenme kartı |
| Başarı | `#7FE09A` (halka, "+320") | ölçüldü (17) | Kalori halkası, yakılan kalori |
| Uyku | `#A9A4FF` | ölçüldü (ana sayfa görseli); PDF ekran 8'de `#A8AFFF` | Uyku kartı |
| Su | `#7FDAFF` | ölçüldü (ana sayfa görseli); PDF ekran 8'de `#80D8F8` | Su kartı |
| Protein | `#7DB8FF` (nokta), `#74AEFF` (çubuk) | ölçüldü (17) | Makro çubuğu |
| Karbonhidrat | `#FFC27F` (nokta), `#FFB168` (çubuk) | ölçüldü (17) | Makro çubuğu |
| Yağ | `#FF9DB0` (nokta), `#FF7893` (çubuk) | ölçüldü (17) | Makro çubuğu |
| Kas vurgusu | `#E6484D` (yaklaşık) | ölçüldü (10) | Kas haritası, hedef kas etiketi |
| Hata | `#FFB4AB` / `#690005` | türetilen (M3 baseline) | Form hatası (tasarımda hata durumu yok) |

> **Hata (Kum, açık tema):** `#BA1A1A` / `#FFFFFF`, türetilen (M3 baseline). Bu tablo koyu temalar içindir; Kum'un değerleri §3.3'tedir.

**Koç notu kartı degradesi:** Sol üstte `fitera.coachNoteStart`, sağ altta `primaryContainer`. Onyx'in ikisi de ölçülen değerdir (`OnyxAccentContainerStart`, `OnyxAccentContainer`). Öteki temalarda başlangıç tasarımda yok; kart rengine %35 `primaryContainer` karıştırılarak üretilir (türetilen).

**Modül kartı degradesi:** Modül renginin doygun hâli, kartın sağ üst köşesinden 130 × 104 dp'lik bir elipsle yayılır: köşede %17,5 opaklık, kenarda sıfır. Simge kutusunun zemini de aynı tondur. Doygun hâl için rengin en parlak kanalı sabit kalır, öteki kanalların ona uzaklığı 1,55 ile çarpılır (dört modülde de ana sayfa görseline en yakın sonucu veren değerler; fark kanal başına en çok 6).

### 3.3 Kum'un anlamsal renkleri

Ana sayfa, beslenme gibi anlamsal renk içeren ekranların Kum versiyonu tasarımda **yok** ve koyu temaların pastel değerleri açık zeminde okunmaz. Bu yüzden modül ve seri renkleri aynı tonlardan, koyulaştırılarak üretildi (türetilen; ana sayfa planıyla onaylandı, 25.12.2026):

| Rol | Değer | Kontrast |
|---|---|---|
| Aktivite | `#C75A2E` | 4,3 : 1 (beyaz kartta) |
| Beslenme | `#2F8A4B` | 4,3 : 1 (beyaz kartta) |
| Uyku | `#7350C6` | 5,7 : 1 (beyaz kartta) |
| Su | `#0683B0` | 4,3 : 1 (beyaz kartta) |
| Aktif/bugün (mercan) | `#B5461F` | 4,6 : 1 (seri rozetinde) |
| Seri rozeti zemini | `#FBE9E2` | |

Modül renkleri metinde değil, simge ve noktalarda kullanılır (gereken en az 3 : 1). Kum'un başarı, makro ve kas vurgusu renkleri hâlâ açık karardır (`decisions.md` → F/13): `Theme.kt`'de koyu değerler geçici olarak kullanılır ve `TODO(F/13)` ile işaretlidir.

---

## 4. Material 3 slot eşlemesi

| M3 slot | Rol |
|---|---|
| `background`, `surface` | Zemin |
| `surfaceContainerLow` | Alt menü zemini |
| `surfaceContainer` | Kart |
| `surfaceContainerHigh` | Ayraç tonu, ikincil kart |
| `surfaceContainerHighest` | Yükseltilmiş yüzey, ilerleme izi, input zemini |
| `onSurface` | Birincil metin |
| `onSurfaceVariant` | İkincil metin |
| `outline` | Kenarlık |
| `outlineVariant` | Ayraç |
| `primary` / `onPrimary` | **Vurgu** / vurgu üstü metin. Radio, checkbox, switch, progress ve odak halkası gibi M3 bileşenleri otomatik olarak vurguyu alır |
| `primaryContainer` / `onPrimaryContainer` | Koç notu kartı / vurgu |
| `inverseSurface` / `inverseOnSurface` | **Birincil buton (CTA)** zemini / metni |
| `secondaryContainer` / `onSecondaryContainer` | Seçili segment ("Orta", "Programım" sekmesi) |
| `tertiary` / `onTertiary` | Mercan aktif vurgu ("Bugün", oynat butonu) |
| `error` / `onError` | Hata |

Material 3'te karşılığı olmayanlar `FiteraExtendedColors` ile verilir (§6).

---

## 5. `Color.kt`

```kotlin
package com.fitera.app.ui.theme

import androidx.compose.ui.graphics.Color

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

// ── GRAFIT (koyu) — zemin/vurgu/metin ölçüldü, diğerleri türetilen ──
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

// ── ADAÇAYI (koyu) — zemin/vurgu/metin ölçüldü, diğerleri türetilen ──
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

// ── KUM (açık) — ölçüldü, işaretliler türetilen ──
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
val DarkError   = Color(0xFFFFB4AB)
val DarkOnError = Color(0xFF690005)
val LightError  = Color(0xFFBA1A1A)
val LightOnError = Color(0xFFFFFFFF)
```

---

## 6. `Theme.kt`

```kotlin
package com.fitera.app.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.fitera.app.data.model.AppTheme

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
    appTheme: AppTheme = AppTheme.ONYX,
    content: @Composable () -> Unit,
) {
    val palette = appTheme.palette()
    CompositionLocalProvider(
        LocalFiteraColors provides palette.toExtended(),
        LocalFiteraTypography provides FiteraBrandTypography, // bkz. typography-system.md §4
    ) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(appTheme.isDark),
            typography = FiteraTypography,
            content = content,
        )
    }
}

/** Kısa erişim: MaterialTheme.fitera.activity gibi. */
val MaterialTheme.fitera: FiteraExtendedColors
@Composable get() = LocalFiteraColors.current
```

- `appTheme` değeri, DataStore'daki tercihten okunan ve `MainViewModel`'in yayınladığı state'ten gelir; kök composable `ui/main/FiteraApp` uygular. Değişince yeni tema, dokunulan noktadan bütün ekrana yayılır (`ui/main/ThemeReveal`; bkz. `decisions.md` → "Uygulama düzeyi tema durumu").
- Sistem çubuklarının (status/navigation bar) ikon rengi `appTheme.isDark`'a göre ayarlanır.
- `ColorScheme` ve genişletilmiş renkler her recomposition'da yeniden üretilmesin diye `remember(appTheme)` ile sarılabilir (performans ölçümüne göre).

---

## 7. Kullanım örnekleri

```kotlin
// Birincil buton (CTA) — vurgu DEĞİL, inverseSurface
Button(
    onClick = { onIntent(GoalIntent.ContinueClicked) },
    colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.inverseSurface,
        contentColor = MaterialTheme.colorScheme.inverseOnSurface,
    ),
) { Text(stringResource(R.string.action_continue), style = MaterialTheme.typography.labelLarge) }

// "Koçundan not" etiketi
Text(
    text = stringResource(R.string.home_coach_note_label),
    style = MaterialTheme.typography.labelSmall,
    color = MaterialTheme.colorScheme.primary,
)

// Protein çubuğu
LinearProgressIndicator(
    progress = { state.proteinProgress },
    color = MaterialTheme.fitera.macroProteinBar,
    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
)
```

> Ortak bileşenler (`FiteraPrimaryButton`, `FiteraChip`, `ModuleCard`, `MacroBar` vb.) bu eşlemeyi bir kez kapsüller. Ekranlar bileşeni kullanır, renk slotunu tekrar seçmez.

---

## 8. Yap / Yapma

**Yap**
- Renklere her zaman `MaterialTheme.colorScheme.*` ya da `MaterialTheme.fitera.*` üzerinden eriş.
- Metin rengini zeminin `on*` çiftinden seç.
- Yeni bir ekranı emülatörde en az **Onyx ve Kum** temasıyla kontrol et (koyu/açık sorunları erken çıkar). Ekran dosyalarına `@Preview` yazılmaz (AGENTS §4.5).
- Anlamsal rengi yalnızca kendi anlamında kullan (uyku moru uyku içindir).

**Yapma**
- `@Composable` içinde ham `Color(0xFF..)` kullanma.
- Birincil butonu vurgu rengine boyama. CTA `inverseSurface`'tir.
- Koyu temalarda büyük metin bloğu için saf beyaz (`#FFFFFF`) kullanma, `onSurface` kullan.
- Bir temanın değerini başka bir temada sabit olarak kullanma (ör. Kum'da Onyx zemini).