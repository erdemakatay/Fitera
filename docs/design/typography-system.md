# Fitera — Tipografi Sistemi

> Fitera'nın tipografisi için **tek doğruluk kaynağıdır**.
> **Önemli:** Tasarım PDF'indeki ekranlar görüntü olarak gömülü. Yazı tipi adları dosyadan okunamadı (PDF'in kendi başlıkları Inter ile yazılmış, ama bu ekranların fontu olduğunu kanıtlamaz). Aşağıdaki **punto değerleri ekran görüntülerinden ölçülerek tahmin edildi** (ekran genişliği 393 dp varsayıldı, glif yüksekliğinden puntoya çevrildi) ve ±2 sp hata payı taşır. Fontlar seçildi (display: Archivo, sans: Inter, 10.12.2026; `decisions.md` → "Marka display fontu", "Arayüz fontu"); kesin ölçüler tasarım kaynağıyla doğrulanmalı.

---

## 1. Temel kural

> Hiçbir `@Composable` içinde ham `TextStyle(fontSize = ...)` yazılmaz. Stiller her zaman `MaterialTheme.typography.<slot>` ya da marka stilleri için `MaterialTheme.fiteraType.<slot>` üzerinden okunur. Ağırlık `Text(fontWeight = ...)` ile ezilmez. Gerekirse slot `.copy(...)` ile türetilir.

---

## 2. Yazı tipi aileleri

Tasarımda iki ayrı karakter var:

| Aile | Görünüm | Nerede | Durum |
|---|---|---|---|
| **Display (marka)** | Geniş (extended), çok kalın, italik, BÜYÜK HARF | Tanıtım başlıkları ("HER YERDE, DİLEDİĞİN AN"), "HESABINI OLUŞTUR", tanıtım butonu "HAYDİ BAŞLAYALIM". Logo font değil, vektör çizimdir (`ui/components/FiteraLogo.kt`) | **Archivo Expanded Black Italic** (Omnibus-Type, SIL OFL 1.1). Değişken Archivo-Italic dosyasından `wdth=125`, `wght=900` sabit kesimi: `res/font/archivo_expanded_black_italic.ttf`. Türkçe karakterlerin hepsi var. Lisans metni: `assets/licenses/archivo_OFL.txt` (10.12.2026) |
| **Sans (arayüz)** | Geometrik-grotesk; büyük başlık ve rakamlarda **ince (Light)**, gövdede Regular/Medium | Diğer bütün metinler | **Inter 4.1** (OFL 1.1): Light, Regular, Medium, SemiBold sabit dosyaları `res/font`'ta |

Karakteristik nokta: Ekran başlıkları ("Antrenman", "Günaydın, Ece") ve büyük metrikler ("69,8", "%18,5", "1.060") **kalın değil, ince (Light)** yazılmış.

```kotlin
// ui/theme/Type.kt — display fontu Archivo; sans doğrulanınca güncellenir
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.fitera.app.R

val FiteraSans: FontFamily = FontFamily(   // Inter 4.1 — sabit kalınlık dosyaları (minSdk 24)
    Font(R.font.inter_light, FontWeight.Light),
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)
val FiteraDisplay: FontFamily = FontFamily(
    Font(R.font.archivo_expanded_black_italic, FontWeight.Black, FontStyle.Italic),
)
```

---

## 3. Material 3 slotları

| Slot | Ağırlık | Boyut / satır (sp) | Tasarımdaki kullanım | Ölçüm |
|---|---|---|---|---|
| `displayLarge` | Light | 64 / 68 | Yağ oranı sonucu "%18,5" | ölçüldü (23) |
| `displayMedium` | Light | 52 / 56 | Vücut ağırlığı "69,8" | ölçüldü (21) |
| `displaySmall` | Light | 40 / 44 | Dinlenme sayacı "01:12" | ölçüldü (13) |
| `headlineLarge` | Light | 34 / 40 | Ekran başlıkları: "Antrenman", "Beslenme", "Kütüphane", "Hedefin ne?", "Görünümünü seç"; hero kart başlığı "Üst vücut" | ölçüldü (8, 9) |
| `headlineMedium` | Light | 30 / 36 | Kalori halkası "1.060"; hareket adı "İncline dambıl press", "Romanian deadlift" | ölçüldü (17), tahmini (13, 14) |
| `headlineSmall` | Light | 26 / 32 | Selamlama "Günaydın, Ece"; modül kartı metrikleri "6.240", "1.240" | ölçüldü (8) |
| `titleLarge` | Medium | 20 / 26 | Kart başlığı "Ev · Üst vücut", "Haftalık hacim" | tahmini |
| `titleMedium` | Medium | 16 / 22 | Liste satırı başlığı: "Üst vücut A", "Kahvaltı", "Bench press", seçenek başlığı "Kas kazanmak" | tahmini |
| `titleSmall` | Medium | 14 / 20 | Kart içi başlık, modül kartı adı "Aktivite" | tahmini |
| `bodyLarge` | Regular | 16 / 24 | Koç sohbet balonu, input metni | tahmini |
| `bodyMedium` | Regular | 14 / 20 | Açıklamalar: tanıtım metni, koç notu, "AI Koç planlarını…" | ölçüldü (1, 8) |
| `bodySmall` | Regular | 12 / 16 | Alt satır: "Tamamlandı · 47 dk", "Barbell · 4 × 8–10", besin makro satırı | tahmini |
| `labelLarge` | SemiBold | 15 / 20 | Buton metni: "Devam et", "Programı kaydet", "Öğüne ekle · 640 kcal" | tahmini |
| `labelMedium` | Medium | 12 / 16 | Çip, segment, sekme metni: "Spor salonu", "Orta", "Programım" | tahmini |
| `labelSmall` | Medium, **BÜYÜK HARF**, harf aralığı 1.5 | 11 / 14 | Bölüm etiketleri: "BUGÜN", "SEVİYE", "KOÇUNDAN NOT", "HAFTADA KAÇ GÜN?", "DEVAM ETMEK İÇİN DOKUN"; alt menü etiketleri | ölçüldü (8, 9) |

> `labelSmall` tasarımda hep büyük harf. Büyük harfe çevirme metne değil **gösterime** uygulanır ve **uygulamanın o anki diline** göre yapılır: TR'de "i → İ", EN'de "i → I". Yerel ayar sabit `tr` olarak verilmez; aksi hâlde İngilizce metin "SETTİNGS" gibi bozulur. Bu çağrı ortak `SectionLabel` bileşeninde kapsüllenir; kullanılacak API bileşen yazılırken doğrulanır (AGENTS §2.2).

```kotlin
package com.fitera.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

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
```

> Negatif harf aralıkları büyük ince başlıkların sıkı görünümünü veren **tahmini** değerlerdir. Font doğrulanınca gözden geçirilir.

---

## 4. Marka (display) stilleri

Material 3'te display fontu için ayrı slot yok. Marka stilleri genişletilmiş bir nesneyle verilir (renk sistemindeki `MaterialTheme.fitera` kalıbının aynısı):

| Slot | Stil | Boyut (sp) | Kullanım | Ölçüm |
|---|---|---|---|---|
| `brandHero` | Display, Black, italik | 30 / 34 | "HESABINI OLUŞTUR" | ölçüldü (5) |
| `brandHeadline` | Display, Black, italik | 24 / 26 | Tanıtım başlıkları: "HER YERDE, DİLEDİĞİN AN", "SENİ TANIYAN YAPAY ZEKÂ KOÇUN.", "TABAĞINI ÇEK, GERİSİ BİZDE." | ölçüldü (1) |
| `brandButton` | Display, Black, italik | 15 / 20 | "HAYDİ BAŞLAYALIM", "KAYIT OL" | tahmini |

> Ağırlık `Black`'tir (Archivo 900). Projede yalnızca Black Italic kesimi var; display stilinde başka ağırlık ya da dik (italik olmayan) kullanım gerekirse yeni kesim eklenir.

```kotlin
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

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
```

`FiteraTheme` (bkz. `color-system.md §6`) `LocalFiteraTypography`'yi de sağlar.

**Vurgu satırı:** Tanıtım başlığında son satır ("SPOR KEYFİ") vurgu rengindedir. Bu ayrı bir stil değil, aynı stilin `colorScheme.primary` rengiyle yazılmasıdır (`buildAnnotatedString` + `SpanStyle(color = ...)`).

---

## 5. Rakamlar ve tabular figürler

Canlı değişen rakamlarda (antrenman süresi "18:42", dinlenme sayacı "01:12", set tablosundaki kg/tekrar, kalori halkası) basamaklar eşit genişlikte olmalı ki metin "zıplamasın":

```kotlin
// MaterialTheme.typography yalnızca composable içinde okunabilir; stil burada türetilir
@Composable
fun RestTimerText(remainingSeconds: Int, modifier: Modifier = Modifier) {
    val timerStyle = MaterialTheme.typography.displaySmall.copy(fontFeatureSettings = "tnum")
    Text(
        text = formatMinutesSeconds(remainingSeconds), // "01:12" — biçimlendirme UI'da (ui katmanındaki yardımcı)
        style = timerStyle,
        modifier = modifier,
    )
}

// Ekranda: RestTimerText(remainingSeconds = state.restRemainingSeconds)
```

> State biçimlenmiş metin değil **ham sayı** (`restRemainingSeconds: Int`) taşır; aşağıdaki "Sayı biçimi" kuralı süreler için de geçerlidir.

> Bu ayrı bir slot değil, ilgili slotun `.copy(...)` ile türetilmiş hâlidir. Ham `TextStyle` yazma kuralını bozmaz. `tnum` özelliği seçilen fontta yoksa etkisizdir. Font doğrulanırken bu da kontrol edilir.

**Sayı biçimi:** Tasarım Türkçe biçim kullanıyor: binlik ayırıcı nokta ("6.240", "8.420 kg"), ondalık virgül ("69,8", "22,5"). Biçimlendirme UI katmanında, uygulama diline göre `NumberFormat` ile yapılır. ViewModel biçimlenmiş metin değil ham sayı taşır.

---

## 6. Yap / Yapma

**Yap**
- Stillere her zaman `MaterialTheme.typography.*` ya da `MaterialTheme.fiteraType.*` üzerinden eriş.
- Rengi stilden ayrı ver: `style = ...bodyMedium`, `color = ...onSurfaceVariant`.
- Büyük harfe çevirmeyi Türkçe yerel ayarla yap.
- Canlı rakamlarda `tnum` kullan.

**Yapma**
- `@Composable` içinde ham `TextStyle(fontSize = 18.sp)` yazma. En yakın slotu seç, gerekirse `.copy()` ile türet.
- Büyük başlıkları kalın yapma. Fitera'da büyük başlık ve metrikler **Light**'tır.
- Display (marka) fontunu arayüz metninde kullanma. Yalnızca tanıtım, kayıt ve logo içindir.
- Aynı hiyerarşi için farklı ekranlarda farklı slot kullanma.