# Fitera — AI Koçlu Fitness Uygulaması

Bu repository, **Fitera** adlı fitness uygulamasının Android kaynak kodlarını içerir. Uygulamanın üç ana alanı var: antrenman (program, hareket kütüphanesi, aktif antrenman), beslenme (fotoğrafla yemek tanıma, makro takibi) ve ilerleme (kilo, yağ oranı, kişisel rekorlar). Hepsini kullanıcının profilini ve geçmişini bilen bir **AI koç** bağlıyor.

Bu dosyadaki kurallar, projede çalışan herkes (insan ya da AI) için **ZORUNLUDUR**. Bir kural başka bir dokümanla çelişirse bu dosya geçerlidir; çelişki fark edilirse iş durdurulur ve kullanıcıya sorulur.

---

## 1) TEKNOLOJİ YIĞINI

| Alan | Seçim |
|---|---|
| Mobil | Android, Kotlin, Jetpack Compose |
| Sunum mimarisi | MVI: State + Intent + Effect (bkz. `docs/mvi/`) |
| DI | Hilt |
| Navigasyon | Compose Navigation |
| Backend | **Supabase**: Auth, Postgres (RLS), Storage, Edge Functions. İstemci kütüphanesi `supabase-kt` |
| Yerel veri | Room (offline-first, UI'ın tek okuma kaynağı), DataStore Preferences |
| Arka plan senkronu | WorkManager |
| Serileştirme | kotlinx.serialization |
| Asenkron | Coroutines + Flow |

---

## 2) GENEL ÇALIŞMA PRENSİPLERİ

### 2.1) Tek seferde dosya limiti

- Hangi işlem olursa olsun tek seferde en fazla 5 (birbiriyle alakalı) dosya üzerinde çalışılır. İş, birbiriyle bağlantılı batch'lere bölünür. Bunun aksi talep edilirse DUR ve EK ONAY iste.
- Bir Supabase migration dosyası da bu limite dahildir.
- Bir batch hem mobil kodu hem veritabanı şemasını değiştiriyorsa, **önce şema** (migration + RLS) batch'i yapılır, mobil taraf sonra gelir.

### 2.2) Uydurmak yasak (NO INVENTING)

Bir işlemde bilgi ya da referans eksikse veya hatalıysa, eksik bilgi uydurulmaz. İşlem durdurulur ve kullanıcıya sorulur. Bu kural özellikle şunları kapsar:

- **Veritabanı:** Tablo, kolon, enum, RLS politikası, bucket ve Edge Function adları yalnızca `supabase/migrations/` ve `supabase/functions/` içinde var olanlardan alınır. Yoksa önce migration **planlanır ve onaylatılır**; mobil kod var olmayan bir kolona göre yazılmaz.
- **Kütüphane sürümleri ve API'leri:** Hafızadan sürüm numarası ya da metot adı yazılmaz. Resmi dokümandan veya Maven'dan doğrulanır.
- **Tasarım değerleri:** Renk, ölçü ve metinler `docs/design/` dosyalarından ve tasarım PDF'inden (`Fitera-Ekranlar.pdf`) alınır. Tasarımda karşılığı olmayan bir öğe eklenmeden önce sorulur.
- **AI davranışı:** AI'ın döndüreceği alanlar (kalori, gramaj vb.) için istemci tarafında sahte değer üretilmez. Değer yoksa UI bunu açıkça gösterir.

### 2.3) Önce planla, sonra kodla

Kod üretmeden önce şunlar sunulur:

1. **Dosya dökümü:** Hangi dosyalar eklenecek, değişecek ya da silinecek ve neden.
2. **Bağımlılık matrisi** (varsa): kütüphane, doğrulanmış sürüm, neden gerektiği.
3. **Supabase değişiklik matrisi** (varsa): migration, tablo/kolon, RLS politikası, index, bucket, Edge Function ve secret.
4. **Açık sorular:** §2.2 kapsamında eksik bilgiler.

Plan sunulur; onay alınmadan implementasyona **başlanmaz**.

### 2.4) Kararları kaydet

Mimari ya da teknik her karar (yeni kütüphane, katman kuralı, şema kararı, bilinçli sapma) `docs/decisions.md` dosyasına, oradaki şablonla işlenir. Kaydedilmeyen karar alınmamış sayılır.

### 2.5) Güvenlik ve sağlık verisi (pazarlıksız)

- Uygulamaya **yalnızca publishable/anon anahtar** girer. `service_role` anahtarı hiçbir koşulda mobil koda, `BuildConfig`'e ya da repository'ye girmez.
- Supabase URL ve anahtar `local.properties` → `BuildConfig` yoluyla okunur. `local.properties` commit edilmez.
- **Her tabloda RLS açıktır.** RLS'siz tablo içeren migration onaylanmaz.
- AI sağlayıcısının anahtarı yalnızca Edge Function secret'ı olarak tutulur. Mobil uygulama AI sağlayıcısına **doğrudan istek atmaz**.
- Kilo, ölçü, beslenme ve sağlık verileri KVKK kapsamında **özel nitelikli veridir.** Açık rıza olmadan sunucuya yazılmaz (bkz. `docs/decisions.md` → "Kayıt ve rıza (KVKK)").
- Kullanıcı fotoğrafları yüklenmeden önce küçültülür ve EXIF/konum bilgisi silinir. Fotoğraflar yalnızca sahibinin okuyabildiği private bucket'ta tutulur.
- Log'lara token, e-posta, sağlık değeri ya da fotoğraf yolu yazılmaz.

---

## 3) ÇIKTI FORMATI

Her **plan** sonrası:

```
## Plan — <iş adı>
**Özet:** <1–3 cümle>
**Dosya dökümü:**
| Dosya | İşlem (ekle/değiştir/sil) | Neden |
**Bağımlılık matrisi:** <yoksa "Yeni bağımlılık YOK">
**Supabase değişiklikleri:** <yoksa "Şema değişikliği YOK">
**Batch'ler:** <5'er dosyalık sıralı liste>
**Açık sorular:** <yoksa "Yok">
```

Her **implementasyon** sonrası:

```
## Yapıldı — <iş adı> (Batch n/N)
**Değişiklikler:** <dosya → ne değişti>
**Doğrulama:** <çalıştırılan komut + sonuç; çalıştırılmadıysa açıkça "DENENMEDİ">
**decisions.md:** <eklenen/güncellenen karar başlığı ya da "Değişiklik yok">
**Sapmalar:** <plandan sapma + gerekçe ya da "Yok">
**Sıradaki:** <sonraki batch>
```

---

## 4) MVI REFERANS YAPISI (ZORUNLU)

MVI'nın tek doğruluk kaynağı `docs/mvi/` klasörüdür. Kısa özet:

- Her ekran `ui/<feature>/<screen>/` altında **üç dosyadan** oluşur:
    - `<Screen>Contract.kt`: `<Screen>UiState` + `<Screen>Intent` + `<Screen>Effect`
    - `<Screen>ViewModel.kt`: `@HiltViewModel`
    - `<Screen>Screen.kt`: `<Screen>Route` (stateful) + `<Screen>Screen` (stateless)
- State `StateFlow` ile, tek seferlik olaylar (navigasyon, snackbar) **`Channel` ile Effect olarak** dışarı verilir. State içinde navigasyon bayrağı **tutulmaz**.
- ViewModel'in tek giriş noktası `onIntent(...)` fonksiyonudur. ViewModel içinde Android/Context/Compose bağımlılığı bulunmaz.
- Kullanıcıya gösterilen metinler ViewModel'de `String` olarak üretilmez, `UiText` olarak taşınır (uygulama TR/EN destekler).
- Varsayılan olarak **UseCase katmanı eklenmez.** Gerekirse açıkça talep edilir ve `decisions.md`'ye işlenir.

Ayrıntılar: [`docs/mvi/mvi-overview.md`](docs/mvi/mvi-overview.md), [`docs/mvi/mvi-contracts.md`](docs/mvi/mvi-contracts.md), [`docs/mvi/mvi-viewmodel-rules.md`](docs/mvi/mvi-viewmodel-rules.md).

---

### 4.1) Paket ve dosya düzeni

Her ekran `ui/<feature>/<screen>/` paketi altında, üç dosya halinde:

- `<Screen>Contract.kt` → `<Screen>UiState` (state) + `<Screen>Intent` (intent) + `<Screen>Effect` (tek seferlik olay)
- `<Screen>ViewModel.kt` → `@HiltViewModel` ViewModel
- `<Screen>Screen.kt` → `<Screen>Route` (stateful) + `<Screen>Screen` (stateless) composable çifti

İstisnalar yalnızca iki tanedir ve `docs/mvi/mvi-overview.md §4`'te tanımlıdır: kendi rotası olmayan sheet/diyalog (`<Name>Sheet.kt` / `<Name>Dialog.kt`) ve durumsuz kaplar (ör. `MainScaffold`, Contract/ViewModel üretilmez).

### 4.2) State

- Tek bir `data class <Screen>UiState` ile temsil edilir.
- Tüm alanlar varsayılan değerlere sahiptir (`= ""`, `= false` vb.).
- Yalnızca saf UI durumunu tutar. Navigasyon bayrağı (`navigateToX: Boolean`) ve onu sıfırlayan `XHandled` intent'i **tutulmaz**.

### 4.3) Intent ve Effect

- `sealed interface <Screen>Intent` ve `sealed interface <Screen>Effect` ile tanımlanır.
- Parametreli aksiyonlar/olaylar `data class`, parametresizler `data object` olur.
- Effect yalnızca tek seferlik olaylar içindir (navigasyon, snackbar, launcher tetikleme). Kalıcı ekran durumu Effect ile taşınmaz.

### 4.4) ViewModel

- `@HiltViewModel` + `@Inject constructor(...)` ile işaretlenir.
- `private val _uiState = MutableStateFlow(<Screen>UiState())` tutar; dışarıya `val uiState: StateFlow<...> = _uiState.asStateFlow()` ile açılır.
- Effect'ler `private val _effect = Channel<<Screen>Effect>(Channel.BUFFERED)` ile tutulur; dışarıya `val effect: Flow<<Screen>Effect> = _effect.receiveAsFlow()` ile açılır.
- Tek giriş noktası `fun onIntent(intent: <Screen>Intent)`; reducer mantığı bir `when` içinde `_uiState.update { ... }` ile çalışır.

### 4.5) Ekran (Compose)

- **`<Screen>Route` (stateful)**: `viewModel: <Screen>ViewModel = hiltViewModel()` alır, `collectAsStateWithLifecycle()` ile state'i toplar, Effect'leri `LaunchedEffect` içinde tüketir (navigasyon burada yapılır) ve stateless gövdeyi besler.
- **`<Screen>Screen` (stateless)**: `state: <Screen>UiState` + `onIntent: (<Screen>Intent) -> Unit` parametreleriyle çizer. Bunların dışında yalnızca `modifier` ve gerekirse `snackbarHostState` alabilir. Geri dâhil tüm navigasyon ve durum değiştiren aksiyonlar `onIntent` üzerinden gider (ör. geri için `BackClicked` intent'i → ViewModel Effect gönderir → Route navigasyonu yapar).
- Ekran dosyalarına (`<Screen>Screen.kt`) `@Preview` **yazılmaz**; ekran emülatörde/cihazda kontrol edilir (bkz. `docs/decisions.md` → "Ekran önizlemeleri").

### 4.6) Katman sınırı

- Katman zinciri sabittir: `ViewModel → <X>Repository (interface) → <X>RepositoryImpl → Room DAO + Supabase datasource` (bkz. `docs/decisions.md` → "Katman derinliği").
- **UseCase katmanı varsayılan olarak EKLENMEZ.** Yalnızca açıkça talep edilirse eklenir ve `docs/decisions.md`'ye işlenir.
- Effect, navigasyon ve repository bu yapının zorunlu parçalarıdır; "talep edilirse eklenir" kapsamında **değildir**.

## 5) PAKET YAPISI

```
com.fitera.app/
├── FiteraApplication.kt          // @HiltAndroidApp
├── MainActivity.kt              // @AndroidEntryPoint
├── ui/
│   ├── <feature>/<screen>/      // Contract + ViewModel + Screen
│   ├── components/              // ortak composable'lar
│   ├── navigation/              // NavHost + rotalar
│   └── theme/                   // Color.kt, Theme.kt, Type.kt
├── data/
│   ├── <feature>/               // <X>Repository (interface) + <X>RepositoryImpl
│   ├── local/                   // Room: db, dao, entity · DataStore
│   ├── remote/                  // Supabase: datasource, dto
│   ├── mapper/                  // Dto ↔ Entity ↔ Model
│   ├── model/                   // uygulama modelleri (UI'ın gördüğü)
│   └── sync/                    // WorkManager senkron işçileri
├── di/                          // Hilt modülleri
└── util/                        // AppError, UiText vb. (bağımlılıksız)
supabase/
├── migrations/                  // şema + RLS (tek doğruluk kaynağı)
└── functions/                   // Edge Functions (AI geçidi vb.)
```

Katman kuralı: `ui` katmanı `data.remote`, `data.local`, `io.github.jan.supabase.*` ve `androidx.room.*` import **edemez**. UI yalnızca `data/model` modellerini ve repository arayüzlerini görür.

---

## 6) DOKÜMAN HARİTASI

| Dosya | Kapsam |
|---|---|
| `docs/decisions.md` | Mimari/teknik karar kayıtları ve açık kararlar |
| `docs/mvi/mvi-overview.md` | MVI akışı, katman sorumlulukları, paket yapısı |
| `docs/mvi/mvi-contracts.md` | State / Intent / Effect kuralları |
| `docs/mvi/mvi-viewmodel-rules.md` | ViewModel, Route/Screen bağlama, DI |
| `docs/backend/supabase.md` | Supabase şema, RLS, Storage, Edge Function, senkron kuralları |
| `docs/design/color-system.md` | 4 tema ve renk token'ları |
| `docs/design/typography-system.md` | Yazı tipi ve tipografi slotları |