# Fitera — MVI Sözleşmesi (Contract) Kuralları

> Bir ekranın State + Intent + Effect tanımları için **tek doğruluk kaynağıdır**.
> Genel akış: [mvi-overview.md](mvi-overview.md) · ViewModel kuralları: [mvi-viewmodel-rules.md](mvi-viewmodel-rules.md)

---

## 1. Temel kural

> Her ekranın State, Intent ve Effect tanımları **tek bir dosyada** toplanır: `<Screen>Contract.kt`. State bir `data class`, Intent ve Effect birer `sealed interface`'tir.

---

## 2. UiState

- `data class <Screen>UiState(...)` biçiminde tanımlanır. **Bütün alanların varsayılan değeri vardır.** Böylece `<Screen>UiState()` her zaman geçerli bir başlangıç durumudur ve `@Preview`'da doğrudan kullanılır.
- Immutable'dır. Güncelleme yalnızca `copy(...)` ile yapılır. Koleksiyonlar `List` / `Set` / `Map` olur, `Mutable*` kullanılmaz.
- Ekranın gözlemlenebilir **bütün** durumunu taşır (single source of truth).
- Yalnızca `data/model` tiplerini ve UI'a özgü basit tipleri içerir. DTO, Room entity ya da Supabase tipi **içermez**.
- Kullanıcıya gösterilecek metinler (hata, bilgi) `String` değil **`UiText`** olur (bkz. §6).
- **Türetilen alanlar** (buton aktifliği, kalan kalori gibi) UI tarafından hesaplanmaz, Intent ile de set edilmez. ViewModel bunları diğer alanlardan üretir (bkz. `mvi-viewmodel-rules.md §4`).
- Yükleme durumları ayrılır: ilk yükleme (`isLoading`, tam ekran) ile arka plan tazeleme (`isRefreshing`, sessiz) aynı alan değildir.

```kotlin
data class RegisterUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val termsAccepted: Boolean = false,        // KVKK + kullanım koşulları (zorunlu)
    val healthConsentGiven: Boolean = false,   // sağlık verisi açık rızası (ayrı)
    val emailError: UiText? = null,
    val passwordError: UiText? = null,
    val isLoading: Boolean = false,
    val isSubmitEnabled: Boolean = false,      // türetilir; doğrudan set edilmez
)
```

---

## 3. Intent

- `sealed interface <Screen>Intent` biçiminde tanımlanır.
- Parametre taşıyan niyetler `data class`, parametresizler `data object` olur.
- Yalnızca **kullanıcı niyetini** ya da **dış dünyadan gelen sonucu** ifade eder:
    - Kullanıcı niyeti: `EmailChanged`, `Submit`, `SetCompleted`, `BackClicked`
    - Launcher/izin sonucu: `PhotoCaptured(uri: String)`, `CameraPermissionResult(granted)`
- Intent alanları Android tipi taşımaz. Launcher'dan gelen `android.net.Uri` Route'ta `toString()` ile `String`'e çevrilerek Intent'e konur; `String` → `Uri` dönüşümü ViewModel'de değil, data katmanında yapılır.
- Sonuç ya da iş mantığı adı **kullanılmaz** (`RegisterSucceeded`, `onLoginSuccess` olmaz). Sonuç ViewModel'in içinde oluşur.
- Navigasyon bayrağını sıfırlayan `…Handled` intent'leri **yoktur**. Navigasyon Effect'tir (bkz. §4).

```kotlin
sealed interface RegisterIntent {
    data class NameChanged(val value: String) : RegisterIntent
    data class EmailChanged(val value: String) : RegisterIntent
    data class PasswordChanged(val value: String) : RegisterIntent
    data object TogglePasswordVisibility : RegisterIntent
    data class TermsToggled(val accepted: Boolean) : RegisterIntent
    data class HealthConsentToggled(val given: Boolean) : RegisterIntent
    data object Submit : RegisterIntent
    data object GoogleSignInClicked : RegisterIntent
    data class GoogleCredentialReceived(val idToken: String) : RegisterIntent
    data object LoginClicked : RegisterIntent
    data object BackClicked : RegisterIntent
}
```

---

## 4. Effect

- `sealed interface <Screen>Effect` biçiminde tanımlanır.
- **Tek seferlik** olaylardır: navigasyon, snackbar, Android launcher'ını başlatma isteği (kamera, izin, Credential Manager).
- ViewModel'de `Channel(Channel.BUFFERED)` ile üretilir, Route'ta `LaunchedEffect` içinde tüketilir.
- **Yasak:** Effect'i UiState içinde bayrak olarak taşımak (`navigateToHome: Boolean`, `showSnackbar: String?`). Konfigürasyon değişiminde olay tekrar tetiklenir.
- Navigasyon Effect'leri **hedefi** anlatır (`NavigateToOnboarding`), nasıl gidileceğini değil. Backstack işlemlerine (`popUpTo` vb.) Route/NavHost karar verir.

```kotlin
sealed interface RegisterEffect {
    data object NavigateToOnboarding : RegisterEffect
    data object NavigateToLogin : RegisterEffect
    data object NavigateBack : RegisterEffect
    data object LaunchGoogleSignIn : RegisterEffect
    data class ShowMessage(val message: UiText) : RegisterEffect
}
```

---

## 5. State mi Effect mi?

| Durum | Nerede? |
|---|---|
| Ekranda **kalıcı** görünen hata (alan altı hata, tam ekran "Tekrar dene") | State (`UiText?`) |
| Gelip geçen bildirim (snackbar, toast) | Effect (`ShowMessage`) |
| Diyalog / bottom sheet açık mı? | State (`isDeleteDialogVisible`) — ekran döndüğünde açık kalmalı |
| Başka ekrana gitme | Effect |
| Kamera / izin / galeri / Google girişi başlatma | Effect (Route launcher'ı çalıştırır), sonuç Intent olarak döner |
| Dinlenme sayacının kalan süresi | State |
| Sayaç bitince titreşim/ses | Effect |

---

## 6. UiText

Uygulama TR/EN desteklediği için ViewModel'de `String` kullanıcı metni üretilmez:

Tip ve çözümleme iki ayrı dosyadadır. `util/` bağımlılıksız kalır (AGENTS §5); Compose/Context gerektiren çözümleme `ui/` katmanındadır:

```kotlin
// util/UiText.kt — yalnızca tip; Compose/Context importu YOK
sealed interface UiText {
    data class Resource(@StringRes val id: Int, val args: List<Any> = emptyList()) : UiText
    data class Dynamic(val value: String) : UiText   // yalnızca sunucudan/AI'dan gelen hazır metin için
}
```

```kotlin
// ui/components/UiTextExt.kt — çözümleme (yalnızca UI katmanı kullanır)
@Composable
fun UiText.asString(): String = when (this) {
    is UiText.Resource -> stringResource(id, *args.toTypedArray())
    is UiText.Dynamic -> value
}

// Composable bağlamı dışında (ör. Route'taki LaunchedEffect içinde snackbar) kullanmak için
fun UiText.asString(context: Context): String = when (this) {
    is UiText.Resource -> context.getString(id, *args.toTypedArray())
    is UiText.Dynamic -> value
}
```

- `@StringRes` yalnızca bir `Int`'tir (`androidx.annotation`, çalışma zamanı bağımlılığı yok). ViewModel `util/UiText.kt`'yi görür ama Context'e ya da Compose'a ihtiyacı olmaz.
- `Dynamic`, AI koç yanıtı gibi zaten kullanıcıya yönelik üretilmiş içerik içindir. Hata metni için `Dynamic` kullanılmaz (bkz. `decisions.md` → "Merkezî hata yönetimi").

---

## 7. Sık yapılan hatalar

- State içinde `mutable` koleksiyon ya da alan tutmak.
- Effect yerine State'e `navigateNow: Boolean` koymak ve sonra `NavigationHandled` intent'i eklemek.
- Intent'leri sonuç odaklı adlandırmak (`OnSaveSuccess`). Niyet odaklı olmalı (`SaveClicked`).
- Türetilen alanı (`isSubmitEnabled`, `remainingCalories`) composable içinde hesaplamak.
- State'e DTO, Room entity ya da `Throwable` koymak.
- Hata metnini ViewModel'de Türkçe `String` olarak yazmak.