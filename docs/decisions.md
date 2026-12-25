# Fitera — Karar Kayıtları

Projede alınan bütün mimari ve teknik kararları, karar geçmişiyle birlikte tutar. Yeni karar bu dosyanın sonuna değil, ilgili bölüme şablonla eklenir. Bir karar değişirse eski hâli silinmez: "Güncelleme" notuyla üstü çizilir ve yeni hâli yazılır.

## Şablon

```
### <Başlık>
- Seçim: <ne seçildi>
- Durum: Onaylı | Öneri — onay bekliyor | Açık
- Tarih: GG.AA.YYYY
- Alternatifler: <değerlendirilip seçilmeyenler>
- Sebep: <neden>
- Kod durumu: Henüz yok | KOD HİZALANDI (<doğrulama komutu> başarılı) | DENENMEDİ
- Dokunulan dosyalar: <liste>
```

**Durum anlamları:** *Onaylı* kullanıcı tarafından kabul edildi. *Öneri* uygulanabilir ama ilgili ilk batch'in planında kullanıcıya yeniden onaylatılır. *Açık* karar verilmedi; ilgili iş bu karar alınmadan başlamaz (AGENTS §2.2).

---

## A. Üst ilkeler

### Uygulama adı ve paket adı
- Seçim: **Uygulama adı "Fitera", paket adı (applicationId) `com.fitera.app`.**
- Durum: Onaylı (kullanıcı kararı)
- Tarih: 07.12.2026
- Alternatifler: "Fitea" / `com.fitea.app` (ilk ad; tasarım PDF'i bu adla hazırlandı)
- Not: ~~Tasarım PDF'inde (`Fitera-Ekranlar.pdf`) logo ("FİTEA") ve bazı metinler hâlâ eski adı taşıyor.~~ **Güncelleme (09.12.2026):** PDF yeni adla güncellendi; açılış ekranı (ekran 1) ve sayfa başlıkları "FİTERA" logosunu taşıyor. Ekranlar uygulanırken ad **Fitera** olarak yazılır. Logo PDF'te yalnızca raster görüntü olarak var; uygulamaya eklenecek vektör/SVG varlık gelene kadar logo varlığı eklenmez (AGENTS §2.2, bkz. F/16).
- Kod durumu: KOD HİZALANDI (`app/build.gradle.kts` → `namespace`/`applicationId = "com.fitera.app"`, `strings.xml` → `app_name = Fitera`, `settings.gradle.kts` → `rootProject.name = "Fitera"`; 07.12.2026 kontrol edildi)
- Dokunulan dosyalar: `app/build.gradle.kts`, `app/src/main/res/values/strings.xml`, `settings.gradle.kts`

### Minimum Değişiklik İlkesi (üst düzey kabul kriteri)
- Seçim: **Mimari kararlar, backend ya da kütüphane değiştiğinde kodun MİNİMUM değişmesini sağlayacak şekilde alınır.** Dış değişimin etkisi tek bir sınırda tutulur.
- Durum: Onaylı
- Tarih: 07.12.2026
- Sebep / somut uygulamalar:
    - **Supabase istemcisi:** `SupabaseClient` yalnızca `di/SupabaseModule` içinde kurulur ve yalnızca `data/remote/*RemoteDataSource` sınıflarında kullanılır. `io.github.jan.supabase.*` importu `data/remote` ve `di` dışında **yasaktır**.
    - **Şema:** DTO'lar `data/remote/dto` içinde izole tutulur, `@SerialName` ile snake_case kolonlara bağlanır. DTO → Entity → Model dönüşümü **ayrı mapper katmanında** (`data/mapper`) yapılır, repository'nin içine yazılmaz. Yeni kolonlar nullable-default ile eklenir, kırıcı değişiklikler mapper'da karşılanır.
    - **Yerel veritabanı:** Room entity'leri UI'a verilmez. UI yalnızca `data/model` modellerini görür.
    - **AI sağlayıcısı:** Mobil uygulama yalnızca Fitera Edge Function'larını bilir. Sağlayıcı değişirse mobil kod **hiç değişmez**.

---

## B. Sunum katmanı

### Dependency Injection
- Seçim: **Hilt**
- Durum: Onaylı
- Tarih: 07.12.2026
- Alternatifler: Koin

### Hilt kurulumu: sürümler ve annotation işleyici
- Seçim: **Hilt 2.59.2 (`hilt-android`, `hilt-compiler`, Gradle eklentisi `com.google.dagger.hilt.android`), annotation işleyici olarak KSP 2.3.15 (kapt değil), `androidx.hilt:hilt-lifecycle-viewmodel-compose` 1.4.0.** Uygulama sınıfı `FiteraApplication` (`@HiltAndroidApp`), `MainActivity` `@AndroidEntryPoint`.
- Durum: Onaylı (kullanıcı kararı)
- Tarih: 08.12.2026
- Alternatifler: Hilt 2.60.x/2.61 — Kotlin stdlib 2.3.21 çeker, AGP 9.2.1 ise Kotlin 2.2.10 ile gelir; Kotlin'i 2.3'e yükseltmek ayrı bir karar olduğu için ertelendi. kapt — KSP'den yavaş, AGP 9 yerleşik Kotlin ile ek yapılandırma ister.
- Sebep: Hilt Gradle eklentisi 2.59'dan itibaren AGP 9 destekler (2.59.1: AGP 9 Jetifier düzeltmesi). KSP 2.3.1 AGP 9 yerleşik Kotlin desteğini getirdi, 2.3.10 AGP 9'da R sınıfı çözümleme hatasını düzeltti. 2.59.2'nin Kotlin stdlib bağımlılığı 2.2.20'dir. Sürümler Maven Central / Google Maven metadata'sından ve Dagger/KSP GitHub sürüm notlarından doğrulandı.
- Not: `hilt-navigation-compose` bu batch'e eklenmedi (navigation-compose'u da çeker); Navigasyon batch'inde eklenir.
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug` başarılı)
- Dokunulan dosyalar: `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `app/src/main/java/com/fitera/app/FiteraApplication.kt`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/fitera/app/MainActivity.kt`

### Navigasyon
- Seçim: **Compose Navigation, tip güvenli (`@Serializable`) rotalarla.** Ana yapı: `auth` grafiği (açılış, tanıtım, kayıt/giriş), `onboarding` grafiği (5 adımlı ilk kurulum), `main` grafiği (alt menü: Ana sayfa · Antrenman · AI Koç · Beslenme · Profil).
- Durum: ~~Öneri — onay bekliyor~~ Onaylı (kullanıcı, 09.12.2026: "NavHost ve tip güvenli rotalar" batch'ini uygulama talebiyle)
- Tarih: 07.12.2026
- Alternatifler: String rotalar. Argüman taşırken encode hatalarına açık olduğu için tercih edilmedi.
- ~~Geçici durum (09.12.2026, kullanıcı onayıyla): NavHost kurulana kadar `MainActivity` doğrudan `ThemeRoute`'u (ilk kurulum · tema seçimi) gösterir.~~ **Güncelleme (09.12.2026):** Geçici giriş noktası kaldırıldı; `MainActivity` yalnızca `setContent { FiteraApp() }` çağırır, ekranlar `ui/navigation/AppNavHost` üzerinden açılır.
- Uygulama (09.12.2026):
    - Bağımlılıklar: `androidx.navigation:navigation-compose` **2.10.2** (Google Maven'daki en yeni kararlı; Kotlin stdlib 2.1.20 ve lifecycle 2.11.0 ister, projeyle uyumlu), Kotlin serialization Gradle eklentisi `org.jetbrains.kotlin.plugin.serialization` **2.2.10** (Kotlin sürümüyle aynı `version.ref = "kotlin"`; Maven Central'da doğrulandı). `kotlinx-serialization-core` 1.7.3 navigation üzerinden geçişli gelir; `-json` eklenmedi (rotalar için gerekmez).
    - Rotalar `ui/navigation/AppDestinations.kt`'de `@Serializable` nesnelerdir; ekran composable'ı `<Screen>Route` adını taşıdığı için rota nesneleri `<Screen>Destination` / `<Feature>Graph` adını alır.
    - Grafikler yalnızca ekranı yazılmış olanlarla kurulur, **yer tutucu ekran yazılmaz**. Şu an: `OnboardingGraph` → `ThemeDestination`. `auth` ve `main` grafikleri ekranları yazıldıkça eklenir. Başlangıç hedefi şimdilik `OnboardingGraph`; ileride oturum durumu + "ilk kurulum tamamlandı" bayrağıyla seçilir.
    - Navigasyon lambdaları yalnızca `AppNavHost`'ta bağlanır; Route'lar `NavController` görmez. Hedefi henüz olmayan geçişler (`ThemeEffect.NavigateToMain`) `AppNavHost`'ta `TODO(Navigasyon)` ile işaretlidir. "Bu temayla başla"nın ilk kurulumu tamamlandı olarak işaretlemesi onboarding akışıyla birlikte eklenir.
    - Kök composable `ui/main/FiteraApp.kt`: `MainViewModel`'den temayı okur, sistem çubuğu stilini `LocalActivity` üzerinden ayarlar, `FiteraTheme { AppNavHost() }` çizer. `MainActivity` yalnızca `enableEdgeToEdge()` + `setContent { FiteraApp() }` içerir.
- **Güncelleme (09.12.2026, kullanıcı kararı):** Tema seçim ekranı kaldırıldı (bkz. D → "Tema seçim ekranı"). NavHost en az bir hedef olmadan kurulamadığı için `ui/navigation/AppNavHost.kt` ve `AppDestinations.kt` de kaldırıldı; `FiteraApp` şimdilik yalnızca tema zeminini çizer (`TODO(Navigasyon)`). Bağımlılıklar, eklenti ve yukarıdaki rota/graf kuralları **geçerlidir**; NavHost ilk ekranla (splash, `auth` grafiği) yeniden eklenir. Uygulama ekranlar PDF sırasıyla yazılarak ilerler. **Ek güncelleme (09.12.2026):** `FiteraApp` ve `MainViewModel` de geri alındı; `MainActivity` şimdilik yalnızca `FiteraTheme { Surface(...) }` çizer.
- **Güncelleme (10.12.2026, kullanıcı onayı: açılış ekranı Batch 2):** NavHost ilk ekranla geri eklendi. `ui/navigation/AppDestinations.kt` → `AuthGraph`, `SplashDestination`; `ui/navigation/AppNavHost.kt` → başlangıç hedefi `AuthGraph`, onun içinde `SplashDestination` → `SplashRoute`. Tanıtım ekranına geçiş (`onNavigateToIntro`) hedef ekran yazılana kadar `TODO(Navigasyon)`. `MainActivity` şimdilik doğrudan `FiteraTheme { AppNavHost() }` çizer (varsayılan tema Onyx); `FiteraApp`/`MainViewModel` tema tercihi saklanmaya başlayınca eklenir.
- **Güncelleme (14.12.2026):** `IntroDestination` eklendi; `SplashRoute.onNavigateToIntro` → `navController.navigate(IntroDestination)`. Kayıt ekranına geçiş (`IntroRoute.onNavigateToRegister`) `TODO(Navigasyon)` (bkz. D → "Tanıtım ekranı").
- **Güncelleme (17.12.2026):** `RegisterDestination` eklendi. Tanıtımdaki "Atla" ve son adımdaki "HAYDİ BAŞLAYALIM" → `navController.navigate(RegisterDestination)` (intro backstack'te kalır). Kayıt ekranının geri oku → `popBackStack()` (intro'ya döner). "Giriş yap" (`RegisterRoute.onNavigateToLogin`) giriş ekranı tasarımda olmadığı için `TODO(Navigasyon)` (F/3).
- **Güncelleme (17.12.2026):** `LoginDestination` eklendi. Kayıttaki "Giriş yap" ve girişteki "Kayıt ol" `AppNavHost` içindeki `navigateBetweenAuthForms` ile bağlanır: hedef yığında varsa `popBackStack(hedef, inclusive = false)` ile ona dönülür (form durumu korunur), yoksa `launchSingleTop` ile üstüne açılır. Her form yığında en fazla bir kez bulunur, gidip gelmek yığını büyütmez. Giriş ekranının geri oku → `popBackStack()` (kayda döner). "Şifremi unuttum" (`LoginRoute.onNavigateToForgotPassword`) ekranı yazılana kadar `TODO(Navigasyon)`.
- **Güncelleme (23.12.2026, kullanıcı onayı: ilk kurulum akışı):** `OnboardingGraph` geri eklenir; hedefleri sırayla `AboutYouDestination` → `GoalDestination` → `ScheduleDestination` → `LimitationsDestination` → `ThemeDestination`. "KAYIT OL" grafiği `popUpTo(AuthGraph) { inclusive = true }` ile açar: ilk sorudayken sistem geri tuşu dolu kayıt formuna dönmez, uygulamadan çıkar. Adımlar arası geri `popBackStack()`'tir. Başlangıç hedefi `AuthGraph` olarak kalır; "ilk kurulum tamamlandı" bilgisi şimdilik tutulmaz (kullanıcı kararı). Son adımın hedefi (`ThemeEffect.NavigateToMain`) ana sayfa yazılana kadar `TODO(Navigasyon)`'dur.
- **Güncelleme (24.12.2026):** İlk kurulum grafiği bağlandı ve kök composable `ui/main/FiteraApp.kt` geri geldi: `MainActivity` yalnızca `enableEdgeToEdge()` + `setContent { FiteraApp() }` içerir, `AppNavHost` `FiteraApp`'in içindedir. İlk kurulumda yalnızca o an açık olan ekran yön değiştirebilir (`AppNavHost` → `navigateFrom`): adım geçişi 420 ms sürer ve bu sırada kapanan ekrana yapılan dokunuş yok sayılır. Bu denetim olmadan geri okuna çift dokunmak iki adım birden geri götürürdü. Sistemin geri hareketi adımlarda geri okuyla aynı işi yapar (`OnboardingScaffold` içindeki `BackHandler`).
- **Güncelleme (25.12.2026, kullanıcı isteği: "ilk kurulumu tamamladıktan sonra ana ekrana geçebilsin"):** `main` grafiği eklendi: `MainGraph` → `HomeDestination`. "Bu temayla başla" ana sayfayı `popUpTo(OnboardingGraph) { inclusive = true }` ile açar: ana sayfadayken sistem geri tuşu kuruluma dönmez, uygulamadan çıkar. Alt menü durumsuz kaptır (`ui/main/MainScaffold.kt`). Antrenman, AI Koç, Beslenme ve Profil sekmeleri ekranları yazılana kadar menüde durur ve dokununca kısa bir "henüz hazır değil" bildirimi verir; grafiğe yer tutucu hedef eklenmez.
- **Güncelleme (25.12.2026, kullanıcı isteği: "giriş yap'a tıklayınca giriş yapmıyor"):** Giriş ekranı ana sayfayı açar: `LoginRoute.onNavigateToMain` → `MainGraph`, `popUpTo(AuthGraph) { inclusive = true }`. Ana sayfadayken sistem geri tuşu giriş formuna dönmez, uygulamadan çıkar. Geçiş `navigateFrom` ile yapılır, düğmeye çift dokunmak ikinci bir ana sayfa açmaz.
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı, 24.12.2026; emülatörde açılıştan ilk kurulumun son adımına kadar ileri ve geri gidildi)
- Dokunulan dosyalar: `gradle/libs.versions.toml`, `build.gradle.kts`, `app/build.gradle.kts`, `ui/navigation/AppDestinations.kt`, `ui/navigation/AppNavHost.kt`, `ui/main/FiteraApp.kt`, `MainActivity.kt`

### Ekran önizlemeleri
- Seçim: **Ekran dosyalarına (`<Screen>Screen.kt`) `@Preview` yazılmaz.** Ekranlar emülatörde/cihazda kontrol edilir; koyu/açık tema sorunları için en az Onyx ve Kum ile bakılır. Stateless gövde Hilt ve ViewModel olmadan çizilebilir kalır (test için).
- Durum: Onaylı (kullanıcı kararı, 10.12.2026: "bunları sil")
- Tarih: 10.12.2026
- Alternatifler: Her ekranda en az Onyx ve Kum `@Preview`'u (önceki kural: AGENTS §4.5, mvi-viewmodel-rules §6, color-system §8). Kullanıcı ekran kodunda tema önizlemesi istemedi.
- Kapsam: Kural ekran dosyaları içindir. Ortak bileşenlerdeki önizleme (`ui/components/FiteraLogo.kt`) bu kararla kaldırılmadı.
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı, 10.12.2026)
- Dokunulan dosyalar: `ui/auth/splash/SplashScreen.kt`, `AGENTS.MD`, `docs/mvi/mvi-overview.md`, `docs/mvi/mvi-viewmodel-rules.md`, `docs/mvi/mvi-contracts.md`, `docs/design/color-system.md`

### Dosya düzeyi sabitlerin yeri
- Seçim: **Dosya düzeyi `private val` / `private const val` sabitleri (ölçü, saydamlık, renk, yol verisi) import'ların hemen altına, ilk tanımdan önce yazılır.** Yeni dosyalar da bu düzende yazılır.
- Durum: Onaylı (kullanıcı kararı, 14.12.2026: "diğer kodlarımda da varsa en üste taşı")
- Tarih: 14.12.2026
- Alternatifler: Sabitleri dosyanın sonunda tutmak (önceki düzen; okuyucu önce Route/Screen'i görür). Kullanıcı üstte görmeyi tercih etti. Editörde katlamak için `// <editor-fold desc="..." defaultstate="collapsed">` kullanılabilir; zorunlu değil.
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı, 14.12.2026)
- Dokunulan dosyalar: `ui/auth/intro/IntroScreen.kt` (kullanıcı taşıdı), `ui/auth/splash/SplashScreen.kt`, `ui/components/CoachRobot.kt`, `ui/components/FiteraLogo.kt`

### Sunum mimarisi — MVI ve tek seferlik olaylar
- Seçim: **MVI (State + Intent + Effect). Tek seferlik olaylar (navigasyon, snackbar, launcher tetikleme) `Channel<Effect>` ile verilir ve Route'ta `LaunchedEffect` içinde tüketilir.** State içinde `navigateToX: Boolean` gibi bayraklar ve bunları sıfırlayan `XHandled` intent'leri **kullanılmaz**.
- Durum: Onaylı (kullanıcı kararı)
- Tarih: 07.12.2026
- Alternatifler: "Effect yok; state bayrağı + `LaunchedEffect` + `XHandled` intent" yaklaşımı.
- Sebep: Bayrak yaklaşımı her tek seferlik olay için ayrı bir `…Handled` intent'i ve sıfırlama kodu gerektirir. Channel, olayın konfigürasyon değişiminde tekrar tetiklenmesini önler ve ViewModel'i navigasyondan habersiz tutar.

### MVI netleştirmeleri (Route/Screen, UiText, Fake, senkron)
- Seçim:
    - ~~Stateless gövde parametresinin adı **`uiState`** olur.~~ **Güncelleme (07.12.2026, kullanıcı kararı):** Parametre adı **`state`** olarak kalır (`state: <Screen>UiState`). ViewModel'deki `StateFlow` özelliği ve Route'taki yerel değişken `uiState` adını korur: `<Screen>Screen(state = uiState, ...)`.
    - Gövde `state` + `onIntent` dışında yalnızca `modifier` ve `snackbarHostState` alabilir.
    - Üç dosya kuralının yalnızca iki istisnası vardır (sheet/diyalog, durumsuz kap); tanımları `mvi-overview.md §4`'te.
    - `UiText` tipi `util/UiText.kt`'de (bağımlılıksız), `asString` çözümlemesi `ui/components/UiTextExt.kt`'de.
    - Intent alanları Android tipi taşımaz; `Uri` Route'ta `String`'e çevrilir.
    - Route, Effect toplayan `LaunchedEffect(Unit)` içinde navigasyon lambdalarını `rememberUpdatedState` ile kullanır.
    - Fake repository release'e çıkmaz; AI alanı döndüren Fake "değer yok" döner, sahte değer üretmez.
    - Senkronu yalnızca `SyncWorker` yapar; ekrandaki tazeleme repository üzerinden işi kuyruğa atar ve bekler.
- Durum: Onaylı (kullanıcı kararı)
- Tarih: 07.12.2026
- Alternatifler: Gövde parametresi için `uiState` (önce seçildi, aynı gün geri alındı); `asString`'in `util/` içinde kalması; ViewModel'den doğrudan senkron çağrısı.
- Sebep: AGENTS.MD ile `docs/mvi/` arasındaki çelişkileri gidermek; `util/` paketini bağımlılıksız tutmak; tek senkron yolu ile çakışmayı önlemek.
- Kod durumu: ~~KOD HİZALANDI — `UiText` (`util/UiText.kt`) ve `asString` (`ui/components/UiTextExt.kt`) ayrımı uygulandı (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı, 09.12.2026).~~ Henüz yok — **Güncelleme (09.12.2026, kullanıcı kararı):** kod geri alındı; proje splash'ten başlayarak ekran sırasıyla yeniden yazılacak. Kurallar geçerlidir, ilgili dosyalar ilk ihtiyaç duyan ekranla eklenir.
- Dokunulan dosyalar: `AGENTS.MD`, `docs/mvi/mvi-overview.md`, `docs/mvi/mvi-contracts.md`, `docs/mvi/mvi-viewmodel-rules.md`, `docs/design/color-system.md`, `docs/design/typography-system.md`

### MVI çekirdek altyapısı
- Seçim: **Ortak bir `MviViewModel`/`BaseViewModel` temel sınıfı YOK; her ekran kendi ViewModel'ini `mvi-viewmodel-rules.md §2` iskeletiyle yazar.** Ekrandan bağımsız çekirdek: `util/UiText.kt`, `ui/components/UiTextExt.kt`, `util/AppError.kt` (+ `Throwable.toAppError()`). `androidx.lifecycle:lifecycle-runtime-compose` ve `lifecycle-viewmodel-compose` **2.11.0** açık bağımlılık olarak eklendi (önceden yalnızca `hilt-lifecycle-viewmodel-compose` üzerinden dolaylı geliyordu); sürüm `lifecycleRuntimeKtx` ile ortak tutulur.
- Durum: Onaylı (kullanıcı kararı)
- Tarih: 09.12.2026
- Alternatifler: Generic `MviViewModel<S, I, E>` temel sınıfı — tekrarı azaltır ama her ekranı tek bir kalıba kilitler ve dokümandaki iskeletten sapar; kullanıcı istemedi. Lifecycle Compose kütüphanelerini dolaylı bırakmak — kodda doğrudan kullanılan API'nin sürümü başka bir kütüphaneye bağlı kalırdı. 2.12.0-alpha07 — alpha olduğu için seçilmedi.
- Sebep: `collectAsStateWithLifecycle()` ve `viewModelScope` her ekranda doğrudan kullanılır. Sürümler Google Maven metadata'sından ve `:app:dependencies` çıktısından (2.11.0'a çözülüyor) doğrulandı.
- Not: `util/ErrorMessages.kt` (`AppError` + `ErrorContext` → `UiText`) hata metinleri belirlenene kadar eklenmedi; ilk sunucu ekranıyla gelir. `AppError.Validation` şimdilik alan bilgisi taşımaz, ilk form ekranında gerekirse genişletilir.
- Kod durumu: ~~KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı, `AppErrorTest` 2/2 geçti)~~ **Güncelleme (09.12.2026, kullanıcı kararı):** `UiText`, `UiTextExt`, `AppError` ve testi geri alındı; ilk ihtiyaç duyan ekranla yeniden eklenir. Lifecycle Compose bağımlılıkları (2.11.0) **yerinde** (KOD HİZALANDI).
- Dokunulan dosyalar: `gradle/libs.versions.toml`, `app/build.gradle.kts`, ~~`app/src/main/java/com/fitera/app/util/UiText.kt`~~, `app/src/main/java/com/fitera/app/ui/components/UiTextExt.kt`, `app/src/main/java/com/fitera/app/util/AppError.kt`, `app/src/test/java/com/fitera/app/util/AppErrorTest.kt`

### State yönetimi
- Seçim: **`StateFlow` + `collectAsStateWithLifecycle()`**
- Durum: Onaylı
- Tarih: 07.12.2026
- Alternatifler: LiveData

### ViewModel enjeksiyonu
- Seçim: **Hilt + `hiltViewModel()`**
- Durum: Onaylı
- Tarih: 07.12.2026
- Not: ~~androidx.hilt 1.3.0 ile~~ **Güncelleme (08.12.2026):** androidx.hilt **1.4.0** ile (paket yolu aar içinden doğrulandı) `hiltViewModel()`, `androidx.hilt.lifecycle.viewmodel.compose` paketinden import edilir. ~~Navigasyon kapsamlı ViewModel için `hilt-navigation-compose` bağımlılığı tutulur.~~ **Güncelleme (09.12.2026):** `hilt-navigation-compose` **eklenmedi**: `hiltViewModel()` (`hilt-lifecycle-viewmodel-compose` 1.4.0) varsayılan olarak `LocalViewModelStoreOwner`'ı kullanır; NavHost içinde bu, hedefin `NavBackStackEntry`'sidir, yani ViewModel zaten hedef kapsamındadır. Graf kapsamlı paylaşılan ViewModel gerekirse `hiltViewModel(viewModelStoreOwner = navController.getBackStackEntry(<Graph>))` kullanılır. **Sürüm ve paket yolu, bağımlılık eklenirken yeniden doğrulanır** (AGENTS §2.2).

### Uygulama düzeyi tema durumu (MainViewModel) ve ayarlar repository'si
- Seçim: **Tema `SettingsRepository` (`data/settings/`) → `SettingsRepositoryImpl` → `PreferencesDataSource` zinciriyle okunur/yazılır; `AppTheme` ↔ saklanan değer dönüşümü `data/mapper/AppThemeMapper.kt`'dedir ve enum adından bağımsız sabit anahtarlar kullanır (`onyx`, `grafit`, `adacayi`, `kum`; bilinmeyen değer → varsayılan tema).** `MainActivity`'nin teması `ui/main/MainViewModel`'in `MainUiState(appTheme, isThemeLoaded)` state'inden gelir; tema ilk kez okunana kadar içerik çizilmez (yanlış temanın bir an görünmemesi için).
- Durum: Onaylı (kullanıcı, 09.12.2026: tema referans ekranı batch'lerini uygulama onayıyla)
- Tarih: 09.12.2026
- Bilinçli sapma: `ui/main/` için `MainContract.kt` yalnızca `MainUiState` içerir; **Intent ve Effect tanımlanmaz, `onIntent` yoktur.** Activity düzeyinde kullanıcı aksiyonu ya da tek seferlik olay bulunmuyor; boş `sealed interface` ve boş `when` yalnızca tören kodu olurdu. Uygulama düzeyi ilk aksiyon/olay (ör. oturum düşünce `auth`'a dönme) geldiğinde üçlü tamamlanır. Ayrıca bir Route/Screen çifti yoktur: tüketici ~~`MainActivity`~~ kök composable `ui/main/FiteraApp.kt`'dir (Güncelleme 09.12.2026, bkz. Navigasyon).
- Alternatifler: Boş `MainIntent`/`MainEffect` ile tam üçlü (kural lafzına uyar, işlevi yok). Temayı `MainActivity`'de doğrudan DataStore'dan okumak (UI'ın `data.local`'a erişmesi yasak, AGENTS §5). Enum adını saklamak (yeniden adlandırma kayıtlı tercihi bozar).
- Kod durumu: ~~KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; `AppThemeMapperTest` 3/3, `MainViewModelTest` 3/3)~~ ~~Henüz yok — **Güncelleme (09.12.2026, kullanıcı kararı):** kod ve testleri geri alındı. Karar, tema tercihinin saklanması gereken ilk ekranda (tema seçimi / uygulama açılışı) yeniden uygulanır.~~ **Güncelleme (24.12.2026):** KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; `SettingsRepositoryImplTest` 5/5, `MainViewModelTest` 2/2, `ThemeRevealTest` 5/5; emülatörde seçilen temanın yeniden açılışta korunduğu, art arda dokunuşta son seçimin kaldığı ve animasyonlar kapalıyken geçişsiz değiştiği görüldü). ~~Şu an `MainActivity` `FiteraTheme`'i varsayılan temayla (Onyx) çizer.~~
- **Güncelleme (23.12.2026, kullanıcı onayı):** Karar, ilk kurulumun tema adımıyla birlikte aynen yeniden uygulanır; kök composable yine `ui/main/FiteraApp.kt`'dir. Yeni olan `ui/main/ThemeReveal.kt`: tema değişince eski ekranın görüntüsü altta kalır, yeni tema son dokunulan noktadan daire olarak açılır (720 ms). Geçiş kökte durur, böylece temayı değiştiren her ekranda (ileride Profil → Tema) aynı çalışır. Sistemde animasyonlar kapalıysa tema geçişsiz değişir.
- Uygulama ayrıntıları (24.12.2026):
    - Tema okunana kadar pencerenin ilk karesi bekletilir (`FiteraApp` → `HoldFirstFrame`). Sistem açılış ekranı o ana kadar yerinde kalır, arada boş ekran görünmez.
    - Durum ve gezinme çubuğu simgelerinin rengi, daire ekranın üst kenarına ulaşınca (yayılmanın %70'inde) değişir. Android 8'den eski sürümlerde gezinme çubuğu simgeleri koyu olamadığı için açık temada arkalarına yarı saydam siyah gelir.
    - Ekranın görüntüsü yalnızca tema değişirken alınır; öteki zamanlarda içerik doğrudan çizilir.
    - `setAppTheme` `Result<Unit>` döner ve hata şimdilik ham `IOException`'dır: `AppError` 09.12.2026'da geri alındı ve henüz yazılmadı (bkz. C → "Merkezî hata yönetimi"). `AppError` geri gelince yalnızca `SettingsRepositoryImpl` değişir.
    - `AppThemeMapperTest` yerine `SettingsRepositoryImplTest` yazıldı. Gerçek bir DataStore dosyasıyla çalışır; sabit anahtarların yanında varsayılan temayı, yeniden açılışı, tanınmayan kaydı ve yazma hatasını da denetler.
- Dokunulan dosyalar: `data/settings/SettingsRepository.kt`, `data/settings/SettingsRepositoryImpl.kt`, `data/mapper/AppThemeMapper.kt`, `di/SettingsModule.kt`, `ui/main/MainContract.kt`, `ui/main/MainViewModel.kt`, `ui/main/FiteraApp.kt`, `ui/main/ThemeReveal.kt`, `MainActivity.kt`, ~~`src/test/.../data/mapper/AppThemeMapperTest.kt`~~, `src/test/.../data/settings/SettingsRepositoryImplTest.kt`, `src/test/.../data/settings/FakeSettingsRepository.kt`, `src/test/.../ui/main/MainViewModelTest.kt`, `src/test/.../ui/main/ThemeRevealTest.kt`

### Kullanıcı metinleri ve lokalizasyon
- Seçim: **Tüm kullanıcı metinleri `strings.xml`'de (TR varsayılan, EN ikinci dil). ViewModel kullanıcıya gösterilecek metni `String` değil, `UiText` (`util/UiText.kt`) olarak üretir. Composable bunu `asString()` ile çözer.**
- Durum: Onaylı (tasarımda Profil → Dil: TR/EN var)
- Tarih: 07.12.2026
- Alternatifler: Türkçe metinlerin doğrudan Kotlin kodunda tutulması. Tek dil için çalışır ama EN desteğiyle uyumsuz.
- Not: Uygulama içi dil değiştirme API'si (per-app language) ilk lokalizasyon batch'inde doğrulanıp bu karara eklenecek. **Durum: Açık** (bkz. F/15).

---

## C. Backend ve veri

### Backend platformu
- Seçim: **Supabase** (Auth, Postgres + RLS, Storage, Edge Functions). Şema, politikalar ve fonksiyonlar `supabase/` klasöründe kod olarak tutulur ve Supabase CLI migration'larıyla uygulanır.
- Durum: Onaylı
- Tarih: 07.12.2026
- Alternatifler: Ayrı bir REST API, Firebase
- Kurallar: `docs/backend/supabase.md`

### İstemci kütüphanesi
- Seçim: **`supabase-kt`** (Auth, Postgrest, Storage, Functions modülleri) + Ktor OkHttp motoru + kotlinx.serialization. Realtime modülü şimdilik **eklenmez** (tasarımda canlı veri ihtiyacı yok).
- Durum: Onaylı (modül listesi öneri)
- Tarih: 07.12.2026
- Alternatifler: Supabase REST'e Retrofit ile doğrudan erişim. Auth/Storage/Functions'ı elle yazmak gerekirdi.
- Not: Sürümler BOM üzerinden eklenir. Hangi BOM sürümünün kullanılacağı ve Ktor motor bağımlılığı **eklenirken doğrulanır**.

### Oturum yönetimi
- Seçim: **Oturum saklama ve access token yenileme `supabase-kt` Auth modülüne bırakılır.** Uygulama, Auth'un oturum durum akışını bir `SessionRepository` ardında dinler. Oturum düşünce kök NavHost `auth` grafiğine döner ve backstack temizlenir.
- Durum: Öneri — onay bekliyor
- Tarih: 07.12.2026
- Alternatifler: Elle yazılmış `SessionManager` + OkHttp `Authenticator` + DataStore'da token saklama. Supabase istemcisi bunu zaten yaptığı için **tercih edilmedi.**
- Not: Oturumun şifreli saklanıp saklanmayacağı **açık karar** (bkz. F).

### Kimlik doğrulama yöntemleri
- Seçim: **E-posta + şifre ve Google ile giriş** (tasarım ekran 05). Şifre en az 8 karakter (tasarımdaki ipucu).
- Durum: Onaylı (tasarımdan)
- Tarih: 07.12.2026
- Not: Google girişinin Android tarafındaki uygulaması (Credential Manager + ID token ile Supabase girişi) ilk auth batch'inde doğrulanıp eklenecek. Giriş, şifremi unuttum ve e-posta doğrulama ekranları tasarımda **yok** (bkz. F).

### Kayıt ve rıza (KVKK)
- Seçim: Kayıt ekranında **iki ayrı onay** var: (1) Kullanım koşulları + KVKK aydınlatma metni (zorunlu, "Kayıt ol" ancak bununla aktif olur), (2) sağlık verilerinin koçluk için işlenmesine açık rıza (ayrı). Rızalar sunucuda **metin sürümü ve zaman damgasıyla** saklanır.
- Durum: ~~Öneri — onay bekliyor~~ Onaylı (kullanıcı kararı, 17.12.2026)
- Tarih: 07.12.2026
- ~~Açık nokta: Açık rıza verilmezse uygulamanın ne yapacağı (yalnız yerel çalışma mı, kayıt engeli mi?) belirlenmeli (bkz. F).~~ **Güncelleme (17.12.2026, kullanıcı kararı):** **İki onay da "Kayıt ol" için zorunludur** (F/4 kapandı). Onay kutusu doğrudan işaretlenemez: her onay kendi metnini tam boy sheet'te açar ve kutu yalnızca metnin **sonuna kadar kaydırılmasıyla aktifleşen** "Kabul ediyorum" butonuyla işaretlenir (kullanıcının metni gördüğünün kanıtı). Kullanım koşulları + KVKK aydınlatma metni **tek sheet**, sağlık verisi açık rıza metni ayrı sheet. İşaretli kutuya dokunmak onayı kaldırır. Uygulama ayrıntıları: D → "Kayıt ekranı".
- Metinler: Kullanıcının talebiyle (17.12.2026: "KVKK metnini sen oluştur, ileride tekrar değiştiririz") **taslak** olarak yazıldı (`strings.xml` → `legal_*`). Veri sorumlusunun unvanı/adresi ve başvuru adresi köşeli parantezli yer tutucudur (`[Veri sorumlusunun unvanı ve adresi]`, `[başvuru e-posta adresi / KEP adresi]`); bilinmeyen bilgi uydurulmadı. **Yayından önce hukuki inceleme ve yer tutucuların doldurulması gerekir.** Metin sürümü (sunucuda rızayla birlikte saklanacak) backend batch'inde belirlenir.
- **Güncelleme (23.12.2026, kullanıcı onayı):** İlk kurulum cinsiyet, doğum yılı ve dikkat edilecek vücut bölgelerini de topladığı için iki taslak metin genişletildi: aydınlatma metninin 7. maddesi ve açık rıza metninin 1. maddesi bu verileri de sayar. Metinler hâlâ taslaktır; hukuki inceleme şartı değişmedi.

### Veri stratejisi — offline-first
- Seçim: **Room, UI'ın tek okuma kaynağıdır.** Yazmalar önce Room'a yapılır ve "senkron bekliyor" olarak işaretlenir. WorkManager işçisi bekleyenleri Supabase'e gönderir (push), sunucudaki değişiklikleri çeker (pull). Repository UI'a `Flow` döner.
- Durum: Onaylı (kullanıcı kararı; ayrıntılar öneri)
- Tarih: 07.12.2026
- Alternatifler: Yalnız online (supabase-kt'ye doğrudan erişim, sonra önbellek eklemek)
- Sebep: Tasarımda Profil → "Bulut senkronizasyonu · Son eşitleme 2 dk önce" anahtarı var. Antrenman sırasında (spor salonu bodrum katı vb.) bağlantı kopabilir; set kaydı kaybolmamalı.
- Öneri ayrıntıları (ilk senkron batch'inde onaylatılacak):
    - Çakışma çözümü: **son yazan kazanır**, `updated_at` sunucuda atanır.
    - Silme: senkronlanan tablolarda yumuşak silme (`deleted_at`).
    - Senkron anahtarı kapalıyken veri yerelde kalır, işçi çalışmaz.
    - Senkronlanmayacak veriler: referans tablolar (hareket kütüphanesi, besin tablosu) yalnızca **çekilir**, yazılmaz.

### Katman derinliği
- Seçim: `ViewModel → <X>Repository (interface) → <X>RepositoryImpl → LocalDataSource (Room DAO) + RemoteDataSource (Supabase)`. Dönüşümler `data/mapper` içinde yapılır: `Dto ↔ Entity ↔ Model`.
- Durum: Onaylı
- Tarih: 07.12.2026
- Kural: Mapper katmanının ötesinde **+1 mimari katman (UseCase tier) eklenmez.** Repository-içi iş kuralı (ör. senkron sırası, rıza kontrolü) kabul edilir.
- Neden interface: Offline-first'te test ve Fake implementasyon (`Fake<X>Repository`) gerekir. Şema hazır değilken ViewModel Fake ile geliştirilir (bkz. `mvi-overview.md §6`).

### Tercih saklama
- Seçim: **DataStore Preferences.** Tema, dil, ilk kurulum tamamlandı bilgisi ve senkron anahtarı burada tutulur. Tema ve dil aynı zamanda profil kaydına senkronlanır (cihaz değişince korunsun).
- Durum: ~~Öneri — onay bekliyor~~ Onaylı (kullanıcı, 09.12.2026: tema referans ekranı batch'lerini uygulama onayıyla)
- Tarih: 07.12.2026
- Not: Çıkış yapınca DataStore'un **tamamı silinmez**, yalnızca kullanıcıya bağlı anahtarlar silinir. Tema ve dil çıkıştan etkilenmez.
- Uygulama (09.12.2026): `androidx.datastore:datastore-preferences` **1.3.0** (Google Maven'daki en yeni kararlı sürüm). Tek `DataStore<Preferences>` örneği `di/DataStoreModule` içinde `PreferenceDataStoreFactory.create` ile (`fitera_preferences` dosyası) `@Singleton` olarak sağlanır. Erişim yalnızca `data/local/preferences/PreferencesDataSource` üzerinden; ham `String` taşır, modele dönüşüm `data/mapper`'da. Okuma sırasında `IOException` boş tercih sayılır. İlk anahtar: `app_theme` (`AppTheme` enum adı). Profil senkronu, profil şeması gelince eklenir.
- Kod durumu: ~~KOD HİZALANDI (`./gradlew :app:assembleDebug` başarılı; DataStore API adları derlemeyle doğrulandı)~~ **Güncelleme (09.12.2026, kullanıcı kararı):** `DataStoreModule` ve `PreferencesDataSource` geri alındı. ~~`datastore-preferences` 1.3.0 bağımlılığı şimdilik yerinde.~~ Bağımlılık da kaldırıldı (kullanıcı kararı, 09.12.2026). Karar (DataStore Preferences) geçerlidir; ilk ihtiyaç duyan ekranda (büyük ihtimalle "ilk kurulum tamamlandı" bayrağı veya tema seçimi) sürüm yeniden doğrulanarak eklenir.
- **Güncelleme (23.12.2026, kullanıcı onayı):** `androidx.datastore:datastore-preferences` **1.3.0** (Google Maven'da yeniden doğrulandı, hâlâ en yeni kararlı sürüm), `DataStoreModule` ve `PreferencesDataSource` tema adımıyla geri eklenir. Tek anahtar `app_theme`'dir; saklanan değer enum adı değil, `AppThemeMapper`'daki sabit anahtardır (`onyx`, `grafit`, `adacayi`, `kum`). "İlk kurulum tamamlandı" anahtarı eklenmez (kullanıcı kararı).
- **Güncelleme (24.12.2026):** KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı). Tercih dosyası bozulursa `ReplaceFileCorruptionHandler` boş tercihlerle yeniden başlar: uygulama açılır, kayıtlı tema varsayılana döner (emülatörde dosya bilerek bozularak denendi).
- Dokunulan dosyalar: `gradle/libs.versions.toml`, `app/build.gradle.kts`, `app/src/main/java/com/fitera/app/di/DataStoreModule.kt`, `app/src/main/java/com/fitera/app/data/local/preferences/PreferencesDataSource.kt`

### Merkezî hata yönetimi
- Seçim: Ham `Throwable` data katmanında **`AppError`** tipine indirgenir (`Network`, `Unauthorized`, `NotFound`, `Conflict`, `Validation`, `Server`, `Unknown`). Supabase/Ktor istisnalarının çevrimi **yalnızca `data/remote`** içinde yapılır. ViewModel `AppError` + `ErrorContext` → `UiText` eşlemesini tek bir yerden (`util/ErrorMessages.kt`) alır. **Bu dosya metin içermez**, yalnızca `strings.xml` kaynak kimliklerine (`UiText.Resource`, bkz. `mvi-contracts.md`) eşler.
- Durum: Onaylı
- Tarih: 07.12.2026
- Sebep: Hata metinleri her ViewModel'de elle yazılırsa tekrar eder ve dağılır. Fitera baştan bu yapıyla başlar.

---

## D. Özellik kararları

### Tema
- Seçim: **4 tema:** Onyx (varsayılan, koyu, şampanya vurgu), Grafit (koyu, soğuk mavi), Adaçayı (koyu, yeşil), Kum (açık). Tema ilk kurulumun 5. adımında seçilir, Profil → Tema'dan değiştirilir. **"Sistem temasını takip et" seçeneği yok** (tasarımda bulunmuyor). Seçim anında bütün ekranlara uygulanır.
- Durum: Onaylı (tasarımdan)
- Tarih: 07.12.2026
- Token'lar: `docs/design/color-system.md`
- Model: `AppTheme` enum'u **`data/model/AppTheme.kt`**'de yaşar. Tercih DataStore'da saklanıp profile senkronlandığı için data katmanı bu tipi bilir; `ui/theme` onu yalnızca kullanır (bağımlılık `ui → data/model` yönünde kalır, AGENTS §5).
- Not (09.12.2026): Şablondan gelen dinamik renk (Material You) ve `isSystemInDarkTheme()` kaldırıldı; tema yalnızca `AppTheme`'den gelir. `ColorScheme` ve genişletilmiş renkler `remember(appTheme)` ile önbelleğe alınır. Yazı tipleri F/12 kapanana kadar `FontFamily.Default`.
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug` başarılı, 09.12.2026)
- Dokunulan dosyalar: `app/src/main/java/com/fitera/app/data/model/AppTheme.kt`, `app/src/main/java/com/fitera/app/ui/theme/Color.kt`, `app/src/main/java/com/fitera/app/ui/theme/Theme.kt`, `app/src/main/java/com/fitera/app/ui/theme/Type.kt`

### Arayüz fontu
- Seçim: **Inter 4.1** (rsms/inter, SIL Open Font License 1.1). Resmi sürüm paketinden (`Inter-4.1.zip`, GitHub releases, 16.11.2024) dört sabit kalınlık dosyası eklendi: `inter_light.ttf`, `inter_regular.ttf`, `inter_medium.ttf`, `inter_semibold.ttf` (her biri ≈ 410 KB). `FiteraSans` bu dört kalınlığı tanımlar; slotların kullandığı ağırlıklar bunlardır (typography-system.md §3). Lisans metni `assets/licenses/inter_OFL.txt`.
- Durum: Onaylı (kullanıcı, 10.12.2026: "yap deneyelim")
- Tarih: 10.12.2026
- Alternatifler: `FontFamily.Default` (Roboto) — açılış ekranında sıradan göründü, kullanıcı daha premium görünüm istedi. Tek değişken font dosyası (`InterVariable.ttf`) — kalınlık ekseni minSdk 24'te ayarlanamaz. İndirilebilir Google Fonts — ilk açılışta ağ ve gecikme ister.
- Sebep: typography-system.md tasarımdaki arayüz metnini zaten Inter'e benzer buluyordu. OFL gömmeye ve ticari kullanıma izin verir. Türkçe karakterler emülatörde doğru çizildi.
- Not: Toplam ≈ 1,6 MB. Kullanılmayan glifler (Kiril, Yunan vb.) alt kümeleme ile atılabilir; ayrı iş olarak bırakıldı.
- Açılış ekranı ayarı: Slogan `bodyMedium.copy(Regular, 12/16 sp, harf aralığı 0,2)`, açıklama `bodyMedium.copy(15/24 sp, harf aralığı 0,1)`, en fazla 320 dp genişlik; renkleri `onSurface` %88 / %68 opaklık (`onSurfaceVariant` bu boyda fazla sönük kaldı; slogan Light + %72 ile de silik bulundu, kullanıcı geri bildirimi 10.12.2026). Değerler referans görselle emülatörde karşılaştırılarak seçildi.
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; emülatörde görsel kontrol, 10.12.2026)
- Dokunulan dosyalar: `res/font/inter_light.ttf`, `res/font/inter_regular.ttf`, `res/font/inter_medium.ttf`, `res/font/inter_semibold.ttf`, `assets/licenses/inter_OFL.txt`, `ui/theme/Type.kt`, `ui/auth/splash/SplashScreen.kt`, `docs/design/typography-system.md`

### Marka display fontu
- Seçim: **Archivo Expanded Black Italic** (Omnibus-Type, SIL Open Font License 1.1). Google Fonts deposundaki değişken `Archivo-Italic[wdth,wght].ttf` dosyasından fontTools ile `wdth=125`, `wght=900` sabit kesimi çıkarıldı ve `res/font/archivo_expanded_black_italic.ttf` olarak eklendi (yaklaşık 134 KB). `FiteraDisplay` yalnızca bu kesimi tanımlar; marka stilleri (`brandHero`, `brandHeadline`, `brandButton`) zaten Black + Italic. Font uygulamaya gömülür (indirilebilir Google Fonts servisi kullanılmaz). Lisans metni `assets/licenses/archivo_OFL.txt`'de dosyayla birlikte dağıtılır.
- Durum: Onaylı (kullanıcı, 10.12.2026: "uygula")
- Tarih: 10.12.2026
- Alternatifler: Ücretli spor/geniş italik fontlar (lisans maliyeti, gömme izni ayrıca alınmalı). Değişken fontu `FontVariation` ile kullanmak; ayar eksenleri API 26+ ister (minSdk 24) ve tek kesim yeterli.
- Sebep: Tasarımdaki tanıtım başlığıyla ("HER YERDE, DİLEDİĞİN AN / SPOR KEYFİ") yan yana çizimde harf biçimleri ve genişlik neredeyse aynı. Türkçe karakterlerin hepsi (İ, Ş, Ğ, Ü, Ö, Ç, ı, Â) dosyada kontrol edildi. Lisans gömmeye ve ticari kullanıma izin veriyor. Tasarımın gerçek font adı bilinmediği için bu bir benzer font seçimidir; tasarım kaynağı farklı bir font gösterirse yalnızca `res/font` ve `Type.kt` değişir.
- Kapsam dışı: Arayüz (sans) fontu hâlâ `FontFamily.Default` (F/12'nin kalan kısmı). Logo font değildir, vektör çizimdir (bkz. F/16).
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; emülatörde Türkçe karakterlerle ("DİLEDİĞİN", "KEYFİ") doğru çizildiği görüldü, 10.12.2026)
- Dokunulan dosyalar: `app/src/main/res/font/archivo_expanded_black_italic.ttf`, `app/src/main/assets/licenses/archivo_OFL.txt`, `app/src/main/java/com/fitera/app/ui/theme/Type.kt`, `docs/design/typography-system.md`

### Tema seçim ekranı (ilk kurulum 5. adım) — MVI referans ekranı
- **Güncelleme (09.12.2026, kullanıcı kararı): EKRAN KODU KALDIRILDI.** Kullanıcı, ekranların PDF sırasıyla (splash'ten başlayarak) yazılmasını ve tema ekranının ilk kurulumda sırası gelince yeniden yazılmasını istedi. Silinenler: `ui/onboarding/theme/` (Contract, ViewModel, Screen), `ThemeViewModelTest`, `strings.xml`'deki tema metinleri. Tema altyapısı (`ui/theme`, `AppTheme`, `SettingsRepository`, DataStore, `MainViewModel`, `FiteraApp`) **kalır**. Aşağıdaki davranış kararları ekran yeniden yazılırken geçerlidir.
- Seçim: **Karta dokununca tema hemen kaydedilir ve bütün uygulamaya uygulanır** (ekran 24'te ekranın tamamı seçilen temaya geçiyor). "Bu temayla başla" yalnızca ileri gider (`ThemeEffect.NavigateToMain`). Seçili tema state'e yalnızca repository akışından yazılır (iyimser güncelleme yok); kayıt başarısız olursa seçim değişmez. Renk örnekleri, temanın kendi şeması `FiteraTheme(appTheme = theme)` ile sarılarak okunur (ham renk sabiti kullanılmaz). Ölçüler ekran 7 ve 24'ten okundu (telefon iç genişliği 594 px ≈ 393 dp).
- Durum: Onaylı (kullanıcı, 09.12.2026: batch'leri uygulama onayıyla; seçim davranışı önerilen yöntem)
- Tarih: 09.12.2026
- Alternatifler: Seçimi yalnızca ekrana uygulayıp "Bu temayla başla"da kaydetmek — ekran 24 ve "Seçim anında bütün ekranlara uygulanır" kararıyla çelişir.
- Açık noktalar: (1) Kayıt hatası kullanıcıya gösterilmiyor; hata metinleri belirlenince `ShowMessage` effect'i eklenir (`TODO(ErrorMessages)`). (2) Geri butonunun erişilebilirlik metni "Geri" tasarımda yok; kullanıcı onayı bekliyor. (3) EN metinler (`values-en/strings.xml`) kullanıcı onayı bekliyor; o zamana kadar uygulama her dilde TR gösterir. (4) ~~Büyük harf etiket dönüşümü ekranda özel yardımcıyla yapılıyor; ikinci kullanımda ortak `SectionLabel` bileşenine taşınır.~~ Büyük harfli etiketler açılış ekranındaki gibi `strings.xml`'de büyük harfle tutulur, dönüşüm yapılmaz (23.12.2026).
- **Güncelleme (23.12.2026, kullanıcı onayı):** Ekran, ilk kurulumun 5. adımı olarak yeniden yazılır (bkz. "İlk kurulum akışı"). Yukarıdaki seçim davranışı geçerlidir; üstüne temanın dokunulan noktadan yayılması eklenir (bkz. B → "Uygulama düzeyi tema durumu"). Geri butonu kayıt ekranındaki "Geri" metnini kullanır.
- Kod durumu: ~~KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; `ThemeViewModelTest` 7/7)~~ ~~Henüz yok (09.12.2026'da kaldırıldı)~~ **Güncelleme (24.12.2026):** KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; `ThemeViewModelTest` 5/5; emülatörde temalar seçilerek denendi). `selectedTheme` kayıt okunana kadar `null`'dır; o ana kadar hiçbir kart seçili görünmez. Önizleme kartının içeriği tasarımdaki sabit örnektir, kullanıcının verisi değildir ve "ÖNİZLEME" etiketi taşır.
- Dokunulan dosyalar: `ui/onboarding/theme/ThemeContract.kt`, `ui/onboarding/theme/ThemeViewModel.kt`, `ui/onboarding/theme/ThemeScreen.kt`, `res/values/strings.xml`, `src/test/.../ui/onboarding/theme/ThemeViewModelTest.kt`, `MainActivity.kt`, `docs/mvi/mvi-overview.md`

### Açılış ekranı (ekran 1) — MVI referans ekranı
- Seçim: **`ui/auth/splash/` altında MVI üçlüsü (`SplashContract`, `SplashViewModel`, `SplashScreen`). Ekranın tamamı dokunulabilir; dokunma `SplashIntent.ScreenTapped` → `SplashEffect.NavigateToIntro` olur. Halkalar ve şampanya yay Compose Canvas ile **sabit** çizilir (animasyon yok). Logo, vektör varlık gelene kadar `brandHero` stilinde "FİTERA" metni olarak çizilir (`TODO(F/16)`). Alttaki 2'li gösterge, açılışın tanıtım akışının 1. adımı olduğunu gösterir (`SplashUiState.pageCount = 2`, `currentPage = 0`). Metinler `strings.xml`'de yalnızca TR; büyük harfli metinler (başlık, "DEVAM ETMEK İÇİN DOKUN") kaynakta büyük harfle tutulur.**
- Durum: Onaylı (kullanıcı, 10.12.2026: logo için 1-a, yay sabit, dokununca intro, sistem splash ayrı karar, EN metin şimdilik yok)
- Tarih: 10.12.2026
- Alternatifler: Logo alanını boş bırakmak (1-b). Yayı yükleme göstergesi gibi canlandırıp otomatik geçmek; tasarımda davranış tanımlı olmadığı için ertelendi.
- Ölçü kaynağı: Halka çapları (dış 284 dp, iç 208 dp), yay (saat 12'den başlayıp 95°, 2 dp), logo boyutu (`brandHero.copy(40 sp / 44 sp)`) ve gösterge (24×2 dp, 4 dp aralık) kullanıcının verdiği ekran 1 referans görselinden ölçüldü (telefon iç genişliği ≈ 393 dp kabul edildi); `docs/design/` dosyalarında karşılığı yok, tasarım kaynağıyla doğrulanmalı.
- Açık noktalar: (1) Kullanıcı marka yazılarının görseldeki fontla **birebir** aynı olmasını istedi; font adı/dosyası bekleniyor (F/12). Ekran fontu yalnızca `MaterialTheme.fiteraType` üzerinden okur, font gelince yalnızca `ui/theme/Type.kt` değişir. **Güncelleme (10.12.2026):** Display fontu Archivo olarak eklendi (bkz. "Marka display fontu"). (2) Görseldeki logo özel çizim (kesikli harfler); birebir görünüm yalnızca SVG ile sağlanır (F/16). **Güncelleme (10.12.2026):** Logo vektör olarak çizildi; metin yerine `FiteraLogo` kullanılıyor (bkz. "Vektör logo"). (3) Android 12+ sistem splash'i (SplashScreen API) ayrı karar (F/18).
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; `SplashViewModelTest` 3/3; emülatörde görsel kontrol yapıldı, 10.12.2026)
- Dokunulan dosyalar: `ui/auth/splash/SplashContract.kt`, `ui/auth/splash/SplashViewModel.kt`, `ui/auth/splash/SplashScreen.kt`, `res/values/strings.xml`, `src/test/.../ui/auth/splash/SplashViewModelTest.kt`, `ui/navigation/AppDestinations.kt`, `ui/navigation/AppNavHost.kt`, `MainActivity.kt`, `docs/mvi/mvi-overview.md`

### Vektör logo
- Seçim: **"FİTERA" logosu, ekran 1 referans görselinden harf harf yeniden çizilmiş vektördür.** Kaynak çizim `docs/design/fitera_logo.svg` (viewport 490,4 × 134). Uygulamada `ui/components/FiteraLogo.kt` aynı yol verisini `ImageVector` olarak kurar: harfler `colorScheme.onSurface`, İ'nin noktası `colorScheme.primary` ile çizilir (4 temada da tema rengi). Açılış ekranında genişlik 140 dp (görselden ölçüldü), yükseklik orandan gelir. `splash_logo` metni ekran okuyucu açıklaması olarak kalır. Logo ile slogan arası `Spacer` 12 dp → 20 dp (metin satırının alt boşluğu kalktığı için; görseldeki harf-slogan aralığı ≈ 25 dp).
- Durum: Onaylı (kullanıcı, 10.12.2026: "aynısını yap", "uygula")
- Tarih: 10.12.2026
- Alternatifler: Logoyu display fontuyla yazmak; harflerdeki kesikler ve özel biçimler fontta yok, kullanıcı reddetti. Tek renkli `res/drawable` vektörü; tint tek renk verdiği için nokta vurgu renginde olamaz.
- Sebep: Logo PDF'te yalnızca raster var. Çizim, görseldeki logonun üstüne konup piksel düzeyinde karşılaştırıldı (25 px yüksek kaynakta ≈ %92 örtüşme; kalan fark kenar yumuşatması). Görseldeki harflerin çevresindeki ince koyu gölge eklenmedi (koyu zeminde görünmüyor).
- Açık nokta: Tasarımcının asıl logo dosyası gelirse `fitera_logo.svg` ve `FiteraLogo.kt` içindeki yol verisi birlikte değiştirilir.
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; emülatörde açılış ekranında görsel kontrol yapıldı, 10.12.2026)
- Dokunulan dosyalar: `app/src/main/java/com/fitera/app/ui/components/FiteraLogo.kt`, `app/src/main/java/com/fitera/app/ui/auth/splash/SplashScreen.kt`, `app/src/main/res/values/strings.xml`, `docs/design/fitera_logo.svg`

### Tanıtım ekranı (splash sonrası, 3 adım)
- Seçim: **`ui/auth/intro/` altında MVI üçlüsü (`IntroContract`, `IntroViewModel`, `IntroScreen`), tek rota (`IntroDestination`), 3 adım `IntroUiState(pageCount = 3, currentPage)` ile tutulur.** Splash'e dokununca intro açılır (splash backstack'te kalır). "Atla" → `IntroEffect.NavigateToRegister`. Birincil buton ("HAYDİ BAŞLAYALIM") son adım değilse adımı ilerletir, son adımda `NavigateToRegister`. ~~Adımlar yalnızca butonla değişir (kaydırma yok)~~, geri tuşu adım geri almaz. Kayıt ekranı yazılana kadar geçiş `AppNavHost`'ta `TODO(Navigasyon)`.
- **Güncelleme (14.12.2026, kullanıcı kararı: "kaydırmalı geçiş olsun"):** Adımlar hem kaydırarak hem butonla değişir. Üst bar, gösterge ve buton sabit kalır, yalnızca adım içeriği (görsel + başlık + açıklama) `HorizontalPager` içinde kayar. Doğruluk kaynağı `IntroUiState.currentPage`'dir: pager oturduğunda (`settledPage`) `IntroIntent.PageChanged(page)` gönderilir (ViewModel aralığa sıkıştırır), butonla gelen adım değişikliğinde pager `animateScrollToPage` ile kayar. Gösterge oturmuş adımı gösterir, sürükleme sırasında ara konumda değişmez. API, projede çözümlenen `androidx.compose.foundation:foundation-android:1.10.5` kaynaklarından doğrulandı (yeni bağımlılık yok).
- 1. adım (AI koç): Üst bar (44 dp `FiteraLogo` + "Atla" `onSurfaceVariant`), vurgu renginde saydam halkalar (yarıçap 120/167/217 dp, alfa 0,10/0,06/0,05) ve robotun arkasında disk (75 dp, dolgu 0,06, kenar 0,22), kullanıcı balonu (`inverseSurface`, sağ alt köşe 4 dp), koç balonu (`surfaceContainer` + `outlineVariant` kenar, yanında `CoachAvatar`), `brandHeadline` başlık, açıklama (`onSurface` %68, en fazla 300 dp), 3'lü gösterge (etkin adım 20×4 dp hap `primary`, diğerleri 4 dp nokta `onSurface` %25), tam genişlik birincil buton (`secondary`/`onSecondary`, 50 dp, `brandButton`).
- 2. adım (form rehberi, 14.12.2026, kullanıcı onayı: "canvastan çizilsin", token'lar "uygun", "57" sabit, yalnızca göğüs ve tanıtıma özel): `ui/components/FormGuideFigure.kt` iskelet figürü, `ui/components/MuscleThumbnail.kt` (`ChestMuscleThumbnail` + `ChestRegion { MID_LOWER, UPPER, INNER }`) göğüs kas küçük resimlerini Canvas'ta çizer. Koordinatlar kullanıcının verdiği 2. adım görselinden ölçüldü (1 px ≈ 1,2 dp; buton 264 px = 317 dp). Robotun aksine **renkler temadan gelir**: gövde çubuğu ve baş `outline` (ölçülen #2C2C2B), uzuvlar `onSurfaceVariant` (#8E8B85), eklemler, odak halkası, kılavuz çizgi ve "SIRT DÜZ" `primary`, kas kartı `surfaceContainer` (#161616), siluet `onSurfaceVariant` %32, kas vurgusu ve etiketler `fitera.muscleHighlight` (#DF464C). Figür 166 × 298 dp, alan daralırsa oranını koruyarak küçülür (`weight(fill = false)` + `heightIn(max)` + `aspectRatio`). Figürle kartlar arası 12 dp, kart 62 dp (köşe 10 dp), kart merkezleri arası 75 dp, etiket kartın 6 dp altında. "SIRT DÜZ" `labelSmall` 12 sp, harf aralığı 3,5 sp, −20° (görselde ≈ 77 dp uzunluk). Kas etiketleri **Medium** 10 sp: görselde Regular görünüyor, ancak kullanıcı küçük boyutta bulanık bulduğu için Medium seçildi (bilinçli sapma, 16.12.2026). Açıklamadaki "57 hareket" hareket kütüphanesi gelene kadar sabit metin. Başlık/açıklama düzeni 1. adımla ortak `StepText` ile çizilir.
- 3. adım (yemek tanıma, 17.12.2026, kullanıcı onayı: renkler ve sabit değerler "onaylıyorum", "tasarıma sadık kal aynısını yap", "Roka?" yerine "Roka"): `ui/components/MealScanFigure.kt` kesikli halkayı, tabağı, yemekleri (bulgur, somon, limon, üç roka yaprağı), etiket çizgilerini ve çizgi uçlarındaki noktaları Canvas'ta çizer; üç tanıma çipi (`Somon · %94`, `Bulgur · %88`, `Roka · %61`) aynı `Layout` içinde görseldeki konumlarına yerleşir. Koordinatlar kullanıcının verdiği 3. adım görselinden ölçüldü (1 px ≈ 1,132 dp; buton 280 px = 317 dp ile kalibre edildi): halka yarıçapı 162 dp, tabak 118 dp, iç çukur 92 dp. **Tabak ve yemek renkleri robot gibi görselden örneklenmiş sabitlerdir** (tabak #ECE8E0, bulgur #D8B676, somon #E8896A, limon #F2D06B, yapraklar #89B075/#6E9A5B/#558342). Halka (`primary` %45), çizgiler (`primary` %60), noktalar (`primary`), çipler (`surfaceContainer` zemin, `outlineVariant` kenar, `onSurface` %85 metin) temadan gelir. Roka çipi düşük güveni göstermek için tasarımdaki gibi `primary` kenar (%55) ve `primary` metinle çizilir. Makro hapı ("640 kcal | P 42 · K 49 · Y 31") halkanın alt kenarına yaslanır: 42 dp yükseklik, `surfaceContainer`, yatay iç boşluk 19 dp, ayraç 1×18 dp `outline`. Yazılar: başlık `brandHeadline`, açıklama ortak `StepText` (en fazla 280 dp, görseldeki 3 satırlık kırılma için), çipler Inter Regular 11 sp, "640" display font 21 sp `primary` (görselde italik; projedeki tek italik font Archivo), "kcal" Inter 11 sp `onSurfaceVariant`, makrolar Inter 11,5 sp `onSurface` %75. Boyutlar emülatörde görselle karşılaştırılarak ayarlandı. **"640", yüzdeler ve makrolar tanıtım çiziminin sabit metnidir, AI çıktısı değildir** (AGENTS §2.2'nin "sahte değer" yasağı gerçek AI alanları içindir; kullanıcı onayı 17.12.2026). Bilinen fark: görseldeki "640" rengi `primary`'den biraz açık (#F2DAAF); tema token'ı korunarak `primary` kullanıldı.
- Robot: `ui/components/CoachRobot.kt` (`CoachRobot`, `CoachAvatar`), görselden piksel koordinatlarıyla Canvas'ta yeniden çizildi. **Bir görsel varlık gibi ele alınır: renkleri temadan değil görselden örneklenmiş sabitlerdir** (kalp yeşili #4CC38A, `Nutrition` #88E29E'den belirgin farklı olduğu için token kullanılmadı). Dekoratiftir, erişilebilirlik metni yok (tasarımda karşılığı yok).
- Durum: Öneri — onay bekliyor (kullanıcı planı "başla" ile onayladı; aşağıdaki varsayılanlar kullanıcıya soruldu, cevap gelmeden uygulandı)
- Tarih: 14.12.2026
- Alternatifler: Her adım için ayrı rota (3 ViewModel, tekrar eden üst bar/gösterge/buton). ~~`HorizontalPager` ile kaydırma (tasarımda davranış tanımlı değil).~~ (14.12.2026'da seçildi, bkz. Güncelleme.) Pager'ın kendi durumunu doğruluk kaynağı yapmak; butonun adımı ilerletmesi ViewModel'den çıkardı, `PageChanged` ile state tek kaynak kaldı. Robot için tema token'ları (Grafit/Adaçayı'da maskot renk değiştirirdi; görselle örtüşmez). Robotu raster olarak eklemek (tasarımcı dosyası yok).
- Ölçü kaynağı: Kullanıcının verdiği 1. adım görseli (telefon iç genişliği ≈ 332 px ≈ 393 dp, 1 px ≈ 1,184 dp); `docs/design/` dosyalarında karşılığı yok. Balon genişlikleri (246/218 dp) ve açıklama genişliği, emülatörde görseldeki satır kırılmaları tutana kadar ayarlandı.
- Açık noktalar: (1) ~~Adım 2 ve 3 tasarımları bekleniyor; o zamana kadar gösterge ilerler ama 1. adımın içeriği görünür (`TODO(Tanıtım 2–3)`).~~ **Güncelleme (16.12.2026):** Adım 2 yapıldı. ~~Adım 3 tasarımı bekleniyor; o zamana kadar 3. sayfada 1. adımın içeriği görünür (`TODO(Tanıtım 3)`).~~ **Güncelleme (17.12.2026):** Adım 3 yapıldı; `TODO(Tanıtım 3)` kaldırıldı. "57" hareket kütüphanesi gelince yeniden değerlendirilecek. Kas haritası ileride hareket kütüphanesinde gerekirse `MuscleThumbnail` genelleştirilir. (2) Robotun tasarımcı dosyası gelirse `CoachRobot.kt` değiştirilir. (3) Splash göstergesi 2'li kaldı; tanıtımın 3 adımıyla ilişkisi kullanıcı kararı bekliyor. (4) EN metinler yok. (5) Kum temasında görsel kontrol yapılmadı.
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; `IntroViewModelTest` 4/4; emülatörde Onyx ile görsel kontrol, splash → intro geçişi ve buton ile adım ilerlemesi görüldü, 14.12.2026)
- Kod durumu (2. adım ve kaydırma, 16.12.2026): KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; `IntroViewModelTest` 7/7; emülatörde Onyx ile kaydırarak ve butonla 2. adıma geçiş, geri kaydırma ve 2. adımın görünümü kontrol edildi)
- Kod durumu (3. adım, 17.12.2026): KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; emülatörde Onyx ile kaydırarak 3. adıma geçildi ve görselle karşılaştırıldı)
- Dokunulan dosyalar: `ui/auth/intro/IntroContract.kt`, `ui/auth/intro/IntroViewModel.kt`, `ui/auth/intro/IntroScreen.kt`, `ui/components/CoachRobot.kt`, `ui/components/FormGuideFigure.kt`, `ui/components/MuscleThumbnail.kt`, `ui/components/MealScanFigure.kt`, `res/values/strings.xml`, `src/test/.../ui/auth/intro/IntroViewModelTest.kt`, `ui/navigation/AppDestinations.kt`, `ui/navigation/AppNavHost.kt`

### Kayıt ekranı (ekran 05, "Hesabını oluştur")
- Seçim: **`ui/auth/register/` altında MVI üçlüsü (`RegisterContract`, `RegisterViewModel`, `RegisterScreen`) + kendi ViewModel'i olmayan `LegalTextSheet.kt` (mvi-overview §4 sheet istisnası).** Ekran yalnızca arayüz ve doğrulamadır; backend yok (repoda `supabase/` ve `supabase-kt` bulunmuyor). "Kayıt ol" ve "Google ile devam et" `TODO(Auth)`: gerçek kayıt, Google girişi ve rızaların sunucuya sürüm + zaman damgasıyla yazılması ayrı planla (önce şema + RLS batch'i) eklenir.
    - State: ad, e-posta, şifre, şifre görünürlüğü, iki onay, açık metin (`openDocument: LegalDocument?`), metnin sonuna ulaşıldı mı (`hasReachedDocumentEnd`), `isSubmitEnabled`. `isSubmitEnabled` her reducer adımında yeniden hesaplanır: ad boş değil, e-posta `x@y.z` biçiminde (ViewModel Android bağımlılığı taşımadığı için `Patterns` yerine regex), şifre ≥ 8 karakter, iki onay verilmiş.
    - Hata metni gösterilmez (tasarımda yok); geçersiz formda "KAYIT OL" pasif kalır.
    - Onay akışı: boş kutu → sheet açılır; satır metnine dokunmak sheet'i her durumda açar; "Kabul ediyorum" metin sonuna kaydırılmadan çalışmaz (ViewModel de kontrol eder); sheet kapatılırsa onay verilmez ve okuma durumu sıfırlanır.
    - Sheet: `ModalBottomSheet` (`@ExperimentalMaterial3Api`, material3 1.3.1 kaynağından doğrulandı), `skipPartiallyExpanded = true`, tutamaçsız, zemin `background`, içerik `statusBarsPadding` ile durum çubuğunun altından başlar. Sona ulaşma `snapshotFlow { scrollState.canScrollForward }` ile algılanır (foundation 1.10.5'te doğrulandı; ölçümden önce `maxValue = Int.MAX_VALUE` olduğu için yanlış tetiklenmez, metin ekrana sığarsa ilk ölçümde tetiklenir). Metin `string-array` başlık/gövde çiftleri olarak tutulur.
- Ölçü ve renk kaynağı: Kullanıcının verdiği ekran 05 görseli (ekran iç genişliği 346 px ≈ 393 dp, 1 px ≈ 1,136 dp); emülatörde Onyx ile karşılaştırıldı. Yatay kenar boşluğu 33 dp; Google ve "KAYIT OL" butonları 52 dp, `CircleShape`, `secondary`/`onSecondary` (tanıtım butonuyla aynı); pasif buton `onSurface` %12 zemin, %45 metin (ölçülen #2B2B2B / #7C7974). Alanlar 49 dp, köşe 12 dp, zemin `surfaceContainer` (ölçülen #141414), kenar 1 dp `outline`, odakta `primary`; etiket `bodySmall` `onSurfaceVariant` 4 dp içeride; alan metni `bodyLarge`. Başlık `brandHeadline`, açıklama `bodyMedium` `onSurface` %68, ayraç metni `labelSmall` + `outlineVariant` çizgiler, Google metni `labelLarge` (buton metni slotu), onay metni `bodySmall` `onSurface` %85, onay kutusu 20 dp köşe 4 dp (işaretli `primary` + `onPrimary` tik, boş 1 dp `outline`), "Giriş yap" `primary`. Üst bar tanıtımla aynı (44 dp logo).
- İkonlar: geri, göz, onay işareti, kapat ve Google işareti `ui/components/FiteraIcons.kt`'de Canvas ile çizilir. `material-icons-core` yalnızca material3 üzerinden dolaylı geliyor ve göz ikonu yalnızca extended pakette; doğrudan kullanılan API'yi dolaylı bağımlılığa bağlamamak ve yeni bağımlılık eklememek için çizim seçildi.
- Durum: Onaylı (kullanıcı, 17.12.2026: plan ve açık soruların cevapları — metni AI yazsın, tek sheet, açık rıza da kabul akışıyla ve zorunlu, tam boy sheet, kaydırınca aktif buton, "Giriş yap" TODO, ölçü/renk eşlemesi uygun)
- Tarih: 17.12.2026
- **Güncelleme (17.12.2026, kullanıcı geri bildirimi: "kelime başlıklarının kalitesi düşük… onay satırlarını biraz aşağı kaydır, aralarında boşluk bırak, ekran daha premium dursun"):** Alan etiketleri ("Adın", "E-posta", "Şifre") `bodySmall` (Regular) → `labelMedium` (Medium 12/16, harf aralığı 0,1); boyut ve renk aynı, 12 sp Regular ikincil renkte koyu zeminde bulanık görünüyordu (2. tanıtım adımındaki kas etiketleriyle aynı çözüm). Onay satırları: şifre ipucundan uzaklık 18 → 30 dp, satırlar arası 16 → 24 dp, metin satır yüksekliği 16 → 18 sp. Bunlar görselden bilinçli sapmadır. **Ek (17.12.2026, kullanıcı isteği):** Sheet'teki "Kabul etmek için metni sonuna kadar kaydır" ipucu da aynı nedenle `bodySmall` → `labelMedium`; başlık ile açıklama arası 4 → 8 dp.
- Bilinçli sapmalar: (1) Alan zemini plandaki `surfaceContainerHighest` yerine ölçülen değere uyan `surfaceContainer`. (2) Sheet'te tasarımda olmayan "Kabul etmek için metni sonuna kadar kaydır" ipucu ve kapat (×) butonu eklendi (pasif butonun nedenini göstermek için); istenmezse kaldırılır. (3) Erişilebilirlik metinleri ("Geri", "Şifreyi göster/gizle", "Kapat") tasarımda yok, ekran okuyucu için eklendi.
- Açık noktalar: (1) Hukuki metinlerin incelenmesi ve yer tutucular (bkz. C → "Kayıt ve rıza"). (2) Backend batch'i: Auth, rıza tablosu (RLS), Google girişi. (3) EN metinler yok. (4) ~~Kum temasında görsel kontrol yapılmadı.~~ Kum'da açılış, tanıtım ve kayıt ekranlarına bakıldı, metinler okunuyor (24.12.2026). Giriş ve şifre sıfırlama ekranlarına Kum'da bakılmadı.
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; `RegisterViewModelTest` 12/12; emülatörde Onyx ile: Atla → kayıt, kutuya dokununca sheet, kaydırmadan kabulün çalışmaması, sona kaydırınca kabul, iki onay + geçerli formla "KAYIT OL"un aktifleşmesi, işaretli kutudan onayın kalkması, geri ile intro'ya dönüş, 17.12.2026)
- Dokunulan dosyalar: `ui/auth/register/RegisterContract.kt`, `ui/auth/register/RegisterViewModel.kt`, `ui/auth/register/RegisterScreen.kt`, `ui/auth/register/LegalTextSheet.kt`, `ui/components/FiteraIcons.kt`, `ui/navigation/AppDestinations.kt`, `ui/navigation/AppNavHost.kt`, `res/values/strings.xml`, `src/test/.../ui/auth/register/RegisterViewModelTest.kt`
- **Güncelleme (18.12.2026, kullanıcı isteği: "hesabını oluştur yazısını ortala, kayıt ol'a tıklayınca giriş yap ekranına ata"):** (1) "HESABINI OLUŞTUR" ve altındaki açıklama ortalandı (`TextAlign.Center`, tam genişlik; açıklama, başlıkla dengeli dursun diye birlikte ortalandı — görselden bilinçli sapma). (2) Geçerli formla "KAYIT OL" → `RegisterEffect.NavigateToLoginAfterRegistration` → giriş ekranı; kayıt ekranı yığından çıkar (`popUpTo(RegisterDestination) { inclusive = true }`), girişten geri basınca dolu kayıt formuna değil intro'ya dönülür. Bu geçici bir akıştır: gerçek kayıt (`TODO(Auth)`) backend batch'inde bu yönlendirmenin önüne girer. E-posta giriş ekranına taşınmaz (rota argümanı gerektirir; gerçek kayıtla yeniden ele alınır). ViewModel pasif formda `SubmitClicked`'i yok sayar. Kod durumu: `./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı, `RegisterViewModelTest` 14/14; emülatör kontrolü YAPILAMADI (emülatör uygulama içeriğini siyah çiziyordu). Dokunulan: `RegisterContract.kt`, `RegisterViewModel.kt`, `RegisterScreen.kt`, `AppNavHost.kt`, `RegisterViewModelTest.kt`.
- **Güncelleme (23.12.2026, kullanıcı isteği: "kayıt olduktan sonra uygulamamızda ilk kurulum sayfası açılsın"):** Geçerli formla "KAYIT OL" → `RegisterEffect.NavigateToOnboarding` → ilk kurulum. 18.12.2026'daki giriş ekranına yönlendirme (2. madde) kalktı; giriş ekranı "Giriş yap" bağlantısından açılmaya devam eder ve değişmedi. Gerçek kayıt (`TODO(Auth)`) yine backend batch'inde bu geçişin önüne girer. Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı, `RegisterViewModelTest` 14/14; emülatörde "KAYIT OL"un ilk kurulumu açtığı görüldü, 24.12.2026).

### Giriş ekranı ("Hesabına gir")
- Seçim: **Tasarımda olmayan giriş ekranı, kullanıcı isteğiyle kayıt ekranının görsel diliyle kuruldu.** Yukarıdan aşağı: üst bar (geri + logo), "HESABINA GİR" (`brandHeadline`), açıklama "Koçun ve ilerlemen kaldığın yerde seni bekliyor." (`bodyMedium`, %68), "Google ile devam et", "VEYA E-POSTA İLE" ayıracı, E-posta ve Şifre alanları (göz ikonu), "En az 8 karakter" ipucu, sağa hizalı "Şifremi unuttum" (`primary`, 13/18 sp), altta "GİRİŞ YAP" (`brandButton`) ve "Hesabın yok mu? **Kayıt ol**". Onay satırları yok; rızalar kayıtta alınır. Ölçü ve renkler kayıt ekranıyla aynıdır, yeni değer yoktur.
- Doğrulama: "Giriş yap" geçerli e-posta **ve en az 8 karakterlik şifreyle** aktifleşir (kullanıcı kararı: kayıttaki kural girişte de geçerli, ipucu gösterilir).
- Ortak bileşenler: Kayıt ekranının `private` üst bar, Google butonu, ayıraç, alan, şifre göz ikonu, alan ipucu, ana buton ve alt bağlantı satırı `ui/components/AuthFormComponents.kt`'ye taşındı (`Auth*` önekiyle). Kayıt ekranının görünümü değişmedi. Bileşenler ortak metinler için mevcut `register_*` anahtarlarını kullanır (Geri, Google, ayıraç, şifreyi göster/gizle); girişe özgü metinler `login_*` anahtarlarındadır. E-posta deseni ve 8 karakter sabiti `LoginViewModel`'de kayıttakinin kopyasıdır. Auth repository'si gelince tek yere taşınır.
- Alternatifler: Başlık için "TEKRAR HOŞ GELDİN" önerildi, kullanıcı uygun bulmadı; kayıttaki "HESABINI OLUŞTUR"a paralel "HESABINA GİR" seçildi (buton "GİRİŞ YAP" olduğu için başlıkta tekrar edilmedi). Giriş ekranında kopya bileşenler yazmak, iki ekran zamanla farklılaşacağı için seçilmedi.
- Bekleyenler: (1) "Şifremi unuttum" ekranı (kullanıcı istedi, sıradaki iş; tasarımda yok). (2) ~~`SubmitClicked` /~~ `GoogleClicked` → `TODO(Auth)` (backend batch'i; `SubmitClicked` için bkz. 25.12.2026 güncellemesi). (3) Hesabı olmayan kullanıcı girişte Google'la devam ederse KVKK/açık rıza akışı backend batch'inde kararlaştırılır (kullanıcı kararı, 17.12.2026). (4) EN metinler yok.
- Durum: Onaylı (kullanıcı, 17.12.2026: plan + "şifremi unuttum ekranı olsun, girişte en az 8 karakter devam etsin, Google rıza konusunu backend batch'ine bırak")
- Tarih: 17.12.2026
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; `LoginViewModelTest` 9/9, `RegisterViewModelTest` 12/12; emülatörde Onyx ile: kayıt → "Giriş yap" → giriş ekranı, e-posta + 8 karakterle butonun aktifleşmesi, geri oku ve sistem geri ile kayda dönüş (kayıt formu korunuyor), giriş → "Kayıt ol" → mevcut kayda dönüş, kayıttan geri ile intro'ya dönüş, 17.12.2026)
- Dokunulan dosyalar: `ui/components/AuthFormComponents.kt`, `ui/auth/register/RegisterScreen.kt`, `ui/auth/login/LoginContract.kt`, `ui/auth/login/LoginViewModel.kt`, `ui/auth/login/LoginScreen.kt`, `ui/navigation/AppDestinations.kt`, `ui/navigation/AppNavHost.kt`, `res/values/strings.xml`, `src/test/.../ui/auth/login/LoginViewModelTest.kt`
- **Güncelleme (18.12.2026, kullanıcı isteği: giriş ve şifre sıfırlamada "robotu ortala, başlığı ortala, mesajı daha profesyonel yap"):** (1) `CoachGreeting` yerleşimi: koç artık yatayda ortada; konuşma balonu koçun **üstünde**, ortalı, metin ortalı, en fazla 280 dp, köşeler eşit 14 dp (yan yerleşimdeki koça bakan sivri köşe kaldırıldı). Balon + koç grubu kahraman alanında dikey ortalı; halkalar koçun merkezinden yayılır (merkez, grubun ölçülen yüksekliğinden çizim anında hesaplanır). (2) "HESABINA GİR" ve "ŞİFRENİ SIFIRLA" ortalandı. (3) Koç mesajları: giriş "Tekrar hoş geldin. Giriş yap, programına ve ilerlemene kaldığımız yerden birlikte devam edelim."; şifre sıfırlama "Endişelenme, birkaç adımda halledeceğiz. Kayıtlı e-posta adresini yaz; şifreni yenilemen için güvenli bir bağlantı göndereyim." (hesabın var olup olmadığını ima etmez). Kod durumu: `./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı; emülatör kontrolü YAPILAMADI (emülatör uygulama içeriğini siyah çiziyordu). Dokunulan: `ui/components/CoachGreeting.kt`, `ui/auth/login/LoginScreen.kt`, `ui/auth/forgotpassword/ForgotPasswordScreen.kt`, `res/values/strings.xml`.
- **Güncelleme (25.12.2026, kullanıcı isteği: "giriş yap'a tıklayınca giriş yapmıyor, sadece üye olup girebiliyorum … düzelt"):** Geçerli formla "GİRİŞ YAP" → `LoginEffect.NavigateToMain` → ana sayfa. Önceden `SubmitClicked` boştu, düğme etkin görünüyor ama hiçbir şey yapmıyordu. Kayıttaki gibi geçici bir akıştır: **hesap ve şifre kontrol edilmez; geçerli biçimde yazılmış her e-posta ve en az 8 karakterlik her şifre kabul edilir**, çünkü hesapları tutan sunucu yok. Gerçek giriş (`TODO(Auth)`) backend batch'inde bu geçişin önüne girer ve o gelmeden yayına çıkılmaz. "Google ile devam et" ve şifre sıfırlama `TODO(Auth)` olarak kalır.
    - Alternatif: Hesabı telefonda saklamak (DataStore'da e-posta ve şifre özeti). Supabase Auth gelince tümüyle atılacak kod ve cihazda şifre özeti demek olduğu için seçilmedi.
    - Bilinen sınırlar: Ad ve kurulum cevapları yalnızca bellekte durduğu için, uygulama kapanıp açıldıktan sonra giriş yapan kullanıcı ana sayfayı adsız ve ilk gün hâliyle görür. Uygulama açıkken kayıt olan kişinin bilgileri, başka bir e-postayla girilse de görünür.
    - Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı, 171/171 test, `LoginViewModelTest` 11/11, 25.12.2026; emülatörde Kum ile: temiz açılışta giriş, kayıttan sonra aynı oturumda giriş (ad görünüyor), düğmeye çift dokunuş, ana sayfada geri tuşu ve ekran klavyesi açıkken giriş denendi. DENENMEDİ: gerçek telefon)
    - Dokunulan dosyalar: `ui/auth/login/LoginContract.kt`, `ui/auth/login/LoginViewModel.kt`, `ui/auth/login/LoginScreen.kt`, `ui/navigation/AppNavHost.kt`, `src/test/.../ui/auth/login/LoginViewModelTest.kt`

### İlk kurulum akışı (kayıt sonrası, 5 adım)
- Seçim: **Kayıttan sonra beş adımlı ilk kurulum açılır. Her adım `ui/onboarding/<screen>/` altında kendi MVI üçlüsü ve rotasıdır, hepsi `OnboardingGraph` içindedir.**
    1. **Seni tanıyalım (`aboutyou`):** cinsiyet, doğum yılı, boy, kilo. Dört soru tek ekranda ve tek ViewModel'dedir (`AboutYouQuestion`), çünkü ortadaki figür dört soru boyunca aynı figürdür ve cevaplarla değişir. İlk soruda geri oku yoktur; diğerlerinde geri, bir önceki soruya döner. Sahnenin çizimi uzun olduğu için `AboutYouStage.kt` dosyasına ayrıldı; kendi Contract'ı ve ViewModel'i yoktur, `AboutYouScreen`'in parçasıdır (onaylı planda yer aldı).
    2. **Hedefin ne? (`goal`):** tasarım sayfa 6. Hedef ve seviye tek seçim, çalışma yeri çoklu seçimdir.
    3. **Haftanı planlayalım (`schedule`):** haftada 1–7 gün, antrenman başına 30–120 dakika (15'er dakika); üstte haftayı gösteren nokta grafiği (1 nokta 5 dakika) ve haftalık toplam.
    4. **Dikkat etmem gereken bir yer var mı? (`limitations`):** omuz, bel, diz, boyun, dirsek, bilek, kalça (çoklu) ya da "Hiçbiri" (bölge seçilirse kalkar, kendisi seçilirse bölgeleri siler). Bölge hem etiketinden hem figürün üstünden seçilir. Koç bu bölgeleri zorlayan hareketleri seçmemek için kullanır.
    5. **Görünümünü seç (`theme`):** tasarım sayfa 7 ve 24; davranışı "Tema seçim ekranı" kararındadır.
- Girişler: **Kullanıcı sayı yazmaz.** Boy dikey cetvelle, kilo yay biçimli kadranla, yıl, gün ve dakika tekerlekle kaydırılarak seçilir; değer değişince hafif titreşim verilir. Seçiciler ekran okuyucuda kaydırıcı (slider) olarak çalışır.
- Figür: `ui/components/BodyFigure.kt`, noktalardan oluşan insan figürüdür; renkleri temadan gelir. Kadın ve erkek bedeni iki eğri takımıdır, sağa sola sürükleyince biri diğerine dönüşür; segmentten seçilince tepeden tabana bir tarama çizgisi geçer. Figür boyla uzar, **kiloyla genişler ve incelir** (kullanıcı isteği). Genişleme beden kitle indeksinden hesaplanır (kadın 22, erkek 24,5 orta değer) ve yalnızca görsel geri bildirimdir: ekranda indeks, sınıf ya da yorum gösterilmez. 4. adımda bölge etiketlerine yer kalsın diye figür orta bedenle çizilir.
- Aralık ve başlangıçlar: doğum yılı bugünden 90–16 yıl öncesi (2026'da 1936–2010, başlangıç 26 yaş), boy 120–230 cm (başlangıç kadın 165, erkek 175), kilo 30–300 kg, yarım kilo adımla (başlangıç, seçilen boyun orta değeri; ör. 165 cm kadın 60 kg, 175 cm erkek 75 kg), 4 gün, 45 dakika.
- Cevapların saklanması: `OnboardingRepository` (`data/onboarding/`). Profil tablosu henüz olmadığı için uygulaması `InMemoryOnboardingRepository`'dir: **cevaplar yalnızca uygulama açıkken bellekte tutulur; diske, sunucuya ve log'a yazılmaz** (AGENTS §2.5). Bu sınıf `Fake<X>Repository` değildir (ağ taklidi ve sahte değer yoktur), ama kalıcı kayıt gelmeden yayına çıkılmaz; profil şeması gelince yalnızca `di/OnboardingModule`'daki hedef değişir. "İlk kurulum tamamlandı" yazısı ve bilgisi yoktur (kullanıcı kararı).
- Uygulama ayrıntıları (24.12.2026):
    - **Geri dönünce cevaplar:** Tamamlanmış adımın cevabı "Devam et"te olduğu gibi geri dönerken de saklanır; adıma yeniden gelince seçimler yerindedir. Yarım kalan 2. adım (ör. yalnızca hedef seçilmiş) saklanmaz.
    - **Yeni kurulum temiz başlar:** 1. adım açılınca `OnboardingRepository.clear()` çağrılır; aynı telefonda daha önce kayıt olan birinin cevapları görünmez.
    - **Başlangıç kilosu:** Kullanıcı kiloyu kendisi seçene kadar kilo, seçilen boya göre değişir ve figür orta bedende kalır.
    - **Sayı yazımı:** Ondalık ayırıcı telefonun dilinden değil, metinlerin dilinden gelir (`strings.xml` → `app_locale`). Metinler Türkçe olduğu sürece İngilizce telefonda da 75,0 yazılır; `values-en` gelince orada `en` olur.
    - **Yazı boyutu ayarı:** Seçicilerdeki büyük rakamlar (yıl, boy, kilo, gün, dakika) yerleşimin parçasıdır, telefonun yazı boyutu ayarıyla büyümez. Öteki metinler büyür; 1,3 katında bütün adımlara bakıldı.
    - **Kare hızı:** Figür kendi haline kaldığında saniyede yaklaşık 30 kare çizilir (pil için), dokunulunca ve kaydırırken ekranın hızında çizilir.
    - **Kısa ekran:** 740 dp ve daha kısa ekranlarda başlık ve boşluklar küçülür; 360 × 640 dp'de bütün adımlara bakıldı.
- Bilinen sınırlar:
    - Cevaplar uygulamanın süreci kapanınca kaybolur. Android arka plandaki uygulamayı kapatıp sonra geri açarsa kullanıcı, önceki cevapları boşalmış hâlde aynı adımdan devam edebilir (koddan okundu, denenmedi). Kalıcı kayıt gelince kapanır.
    - ~~"Bu temayla başla" ana sayfa yazılana kadar bir yere gitmez.~~ **Güncelleme (25.12.2026):** Ana sayfayı açar (bkz. "Ana sayfa").
    - Ekranlar dikey tasarlandı. Telefon yan çevrilince uygulama çalışır, cevaplar durur; ama figür çok küçülür ve 4. adımda bölge etiketleri başlığın üstüne gelir (bkz. F/19).
- Ölçü ve renk kaynağı: 2. ve 5. adım PDF sayfa 6, 7 ve 24'ten ölçüldü (üst çubuk 48 dp, seçenek kartı 60 dp, segment 52 dp, çip 44 dp, ana buton 56 dp, kenar boşluğu 24 dp). 1., 3. ve 4. adım tasarımda yoktu; kullanıcının onayladığı dokunulabilir prototip esas alındı. Renkler yalnızca tema token'larıdır; ana buton `inverseSurface`'tir.
- Durum: Onaylı (kullanıcı, 23.12.2026: prototip ve plan; düzeltmeleri: "ilk kurulum tamamlandı" yazısı yok, figür kiloyla da değişsin, süre 120 dakikaya kadar, 1 ve 7 gün de olsun)
- Tarih: 23.12.2026
- Alternatifler: Dört tanışma sorusu için dört ayrı rota (figür her geçişte yeniden kurulurdu). Sayıların klavyeyle girilmesi (kullanıcı istemedi). Figür için hazır görsel ya da video (iki beden arasında geçiş ve boy/kilo değişimi yapılamaz, dört tema için ayrı dosya gerekir). Cevapları DataStore'a yazmak (sağlık verisi, rıza kaydı ve profil şeması olmadan kalıcı saklanmaz).
- Not: Yıl için `java.util.Calendar` kullanılır; minSdk 24'te `java.time` desugaring ister ve o karar hâlâ öneri durumundadır (bkz. E → "Tarih/saat API'si").
- Kod durumu: ~~Henüz yok~~ KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı, 127/127 test, 24.12.2026; emülatörde (Pixel 7a, Android 17) kayıttan son adıma kadar bütün sorular, geri dönüş, tema seçimi, küçük ekran, büyük yazı ve animasyonsuz kullanım denendi. Release derlemesi de açıldı ve kayıttan kilo sorusuna kadar çalıştı. Akıcılık emülatörde kesin ölçülemedi: kaydırırken 12–25 kare/sn arasında oynadı, sürenin çoğu emülatörün grafik çevirisinde geçti; gerçek telefonda bakılmalı. DENENMEDİ: gerçek telefon, ekran okuyucu, Android'in uygulamayı arka planda kapatması)
- Dokunulan dosyalar: `data/model/OnboardingAnswers.kt`, `data/onboarding/OnboardingRepository.kt`, `data/onboarding/InMemoryOnboardingRepository.kt`, `di/OnboardingModule.kt`, `ui/onboarding/aboutyou/`, `ui/onboarding/goal/`, `ui/onboarding/schedule/`, `ui/onboarding/limitations/`, `ui/onboarding/theme/`, `ui/components/BodyFigure.kt`, `ui/components/BodyFigureGeometry.kt`, `ui/components/BodyAreas.kt`, `ui/components/ScrollPickerState.kt`, `ui/components/RulerPicker.kt`, `ui/components/WheelPicker.kt`, `ui/components/OnboardingScaffold.kt`, `ui/components/OnboardingChoices.kt`, `ui/components/FiteraIcons.kt`, `ui/auth/register/` (Contract, ViewModel, Screen), `ui/navigation/AppDestinations.kt`, `ui/navigation/AppNavHost.kt`, `res/values/strings.xml`, `docs/mvi/mvi-overview.md`; testler: `src/test/.../data/onboarding/`, `src/test/.../ui/onboarding/`, `src/test/.../ui/components/`, `src/test/.../testing/FrameClock.kt`

### Ana sayfa (`home`)
- Seçim: **Ekranın düzeni kullanıcının 25.12.2026'da gönderdiği görseldir (390 × 844). İki fark var, ikisi de kullanıcı isteği: "Koçundan not" kartı antrenman kartının altına girmez, 10 dp boşlukla ayrı bir karttır; kartlar ekranın boyuna göre uzar ve altta boşluk kalmaz.**
    - **Bölümler:** tarih ve selamlama, antrenman kartı, koç notu, "Bugün" başlığı ve hedef yüzdesi, dört modül kartı (aktivite, beslenme, uyku, su), alt menü.
    - **Yalnızca gerçek veri:** Program, seri, koç notu, adım, öğün ve uyku kaynakları henüz yok; uygulama bunlar için sayı üretmez (AGENTS §2.2). `TodayRepository` bu alanları `null` döndürür ve ekran ilk gün hâlini çizer: antrenman kartında kurulum cevapları ("Haftada 4 gün", "45 dk · Kas kazanmak · Orta"; cevap yoksa "Hadi başlayalım") ve "İlk programını oluştur" düğmesi, modül kartlarında "Adım verisi bağlı değil" gibi kısa bir açıklama. Görseldeki dolu hâl aynı ekranın veri gelmiş durumudur; kaynaklar bağlandıkça kart kart dolar.
    - **İlk program kartı (kullanıcı isteği, 25.12.2026: "daha düzgün yap ve ortala"):** Program yokken kartın içi tek eksende ortalanır: başlık, varsa kurulum cevapları, altında artı simgeli "İlk programını oluştur" düğmesi. Üstteki "İLK PROGRAMINI OLUŞTUR" etiketi ve sağdaki yazısız artı düğmesi kalktı, etiketin sözleri düğmeye geçti. Düğme 50 dp yüksekliğinde bir haptır, yazısı `labelLarge`'dır. "Hadi başlayalım" hâlinde kart eski boyundadır (144 dp), kurulum cevapları varken 22 dp uzar. Program oluşunca kart görseldeki düzene döner: antrenman adı solda, oynat düğmesi sağda.
    - **Koç notu:** Koç bağlanana kadar kurulumun son cevabını söyler ("Programını kurarken dizini zorlayan hareketleri seçmem."). Bu bir AI yanıtı değil, sabit metindir.
    - **Su elle girilir (F/14 kapandı):** Artıya dokunmak bir bardak (200 ml) ekler, basılı tutmak bardağı doldurmaya devam eder, eksi bir bardak geri alır. Artıya her basış en az bir bardak ekler. Günlük hedef 2.500 ml, görseldeki kart boyunda noktalı ızgaranın bir sırası 100 ml'dir. Kart uzayınca noktaların arası açılmaz, sıra eklenir; depo yine günlük hedefte dolar. Miktar güne bağlıdır, gece yarısından sonra sıfırdan başlar.
    - **Hedef yüzdesi:** Aktivite, beslenme, uyku ve suyun ortalamasıdır (her biri en fazla %100). Dördü de yoksa gösterilmez; eksik veriyle yanıltıcı bir yüzde çıkmasın.
    - **Ekranı doldurma (kullanıcı isteği, 25.12.2026: "altta boşluklar var"):** Kartlar alt menünün 16 dp üstüne kadar uzanır. Boşta kalan yükseklik üç modül kartına eşit paylaştırılır, su kartı da onlarla aynı boyda kalır. Değer kartın altına iner, grafik yazıya yer kaldığı kadar büyür. İçerik ekrana sığmıyorsa kartlar görseldeki boydadır ve ekran kayar.
    - **Selamlama (kullanıcı isteği, 25.12.2026):** Her kelime büyük harfle başlar: "Günaydın" (05.00–12.00), "İyi Günler" (12.00–18.00), "İyi Akşamlar" (18.00–22.00), "İyi Geceler" (22.00–05.00).
    - **Selamlamadaki ad:** Kayıt formundaki ad `ProfileRepository`'de yazıldığı gibi tutulur. Ekranda her kelimesinin baş harfi büyük, gerisi küçük gösterilir ("erdem" ve "ERDEM" → "Erdem"; `util/PersonName.kt`, kullanıcı isteği). Ad yoksa selamlama adsız yazılır.
    - **Noktalı grafikler:** Adım için 45 noktalı merdiven, beslenme için 53 noktalı tabak, uyku için 73 noktalı ay. Hepsi yandığında hedef tamamdır. Kartlar hareketsizken kare çizilmez.
    - **Kurulumdan geçiş:** Son adımdaki örnek antrenman kartı ve düğmesi ana sayfadaki antrenman kartına dönüşür (`SharedTransitionLayout`, `ui/components/ScreenTransitions.kt`). Örnek kart ekranda tam görünmüyorsa ekranlar düz solarak değişir. Karta kırpma biçimi (`clipInOverlayDuringTransition`) verilmez: Compose Animation 1.10.5'te kırpma karttan geride kalıyor, kart bir an kayboluyor ve düğme kesik görünüyordu. Köşeleri kartın kendi arka planı çizer. Düğme daireden hap biçimine açılırken içindeki yazı baştan son boyunda ölçülür (`finalSizeInTransition`), dar düğmeye sığmak için kare kare küçülüp büyümesin. Kurulum adımları geri yığınından silinir, ana sayfada geri tuşu uygulamadan çıkar.
    - **Henüz olmayan ekranlar:** Antrenman, AI Koç, Beslenme, Profil ve program oluşturma yazılmadı. Dokununca menünün üstünde "… henüz hazır değil" yazar, boş bir ekran açılmaz.
    - **Saat:** Selamlama ve gün, uygulama öne geldiğinde ve ekran açıkken her çeyrek saatte bir yenilenir.
    - **Sığdırma:** Selamlama, antrenman adı, ilk program düğmesi, kart başlıkları ve değerler tek satırdır; sığmazsa yarı boya kadar küçülür (`FittedText`). Seri rozeti etiketin yanına sığmazsa alt satıra geçer. Alt menünün yazısı büyük yazı ayarında en çok 1,1 kat büyür, dar sekmelerde kesilmesin. Metinler satır yüksekliğinin tamamını kaplar (`withFullLines`), görseldeki boşluklar böyle tutar.
- Saklama: `InMemoryProfileRepository` ve `InMemoryTodayRepository`, `InMemoryOnboardingRepository` ile aynı kurala uyar: yalnızca bellekte tutulur, diske, sunucuya ve log'a yazılmaz; kalıcı kayıt gelmeden yayına çıkılmaz.
- Durum: Onaylı (kullanıcı, 25.12.2026: görsel, kart düzeltmesi ve "ana ekranı tasarlayan kodu yaz"; 24.12.2026'da sunulan plan). İlk program kartının ortalanması kullanıcı isteğidir, düğmenin yazılı hap olması uygulama sırasında seçildi ve kullanıcıya bildirildi.
- Tarih: 25.12.2026
- Alternatifler: İlk program kartında etiketi bırakıp yuvarlak artı düğmesini başlığın altına ortalamak (kart yaklaşık 25 dp uzuyor, düğmenin ne yaptığı yine yazmıyordu), düğmeyi kart genişliğinde yapmak (başlıktan ağır duruyordu), yazıyı solda bırakıp düğmeyle dikeyde hizalamak (içerik ortalanmıyordu). Görseldeki sayıları uygulamaya sabit yazmak (kullanıcıya kendi verisi gibi görünürdü; AGENTS §2.2 yasaklıyor). Antrenman ve not kartını üst üste bindirmek (kullanıcı istemedi). Ayrı bir `WaterRepository` (Health Connect ve öğünler gelince ana sayfa dört ayrı kaynağı birleştirmek zorunda kalırdı). Noktalardan oluşan insan figürünü ana sayfaya da koymak (prototipte denendi, kullanıcı istemedi).
- Not: Gün ve selamlama için `java.util.Calendar` kullanılır (bkz. E → "Tarih/saat API'si").
- Bilinen sınırlar:
    - Uygulamayı yeniden açan kullanıcı ana sayfaya doğrudan gelmez, her seferinde giriş yapar: oturum ve "ilk kurulum tamamlandı" bilgisi henüz tutulmuyor (kullanıcı kararı, 23.12.2026).
    - Uygulamanın süreci kapanınca ad, kurulum cevapları ve su silinir; sonra giriş yapan kullanıcı ana sayfayı adsız ve ilk gün hâliyle görür (bkz. "Giriş ekranı").
- Kod durumu: KOD HİZALANDI (`./gradlew :app:assembleDebug :app:testDebugUnitTest` başarılı, 171/171 test, 25.12.2026; emülatörde kayıttan ana sayfaya Onyx ve Kum ile geçildi, geçiş yavaşlatılıp kare kare kontrol edildi. Dolu hâl kullanıcının görseliyle ölçülerek karşılaştırıldı: yerler 1–2 dp, renkler kanal başına 6 birim içinde. Ekranı doldurma 360 × 640, 360 × 800, 390 × 844, 411 × 923, 412 × 1000 ve 430 × 932 dp'de, büyük yazı (1,3 ve 2,0) 411 × 923'te denendi. Kayıtta küçük harfle yazılan ad ana sayfada "Erdem" olarak görüldü. Dört selamlama da emülatörün saat dilimi değiştirilerek ekranda görüldü. İlk program kartı ortalandıktan sonra 360 × 640, 360 × 800, 390 × 844 ve 411 × 923 dp'de, büyük yazıda (1,3 ve 2,0), Onyx ve Kum'da bakıldı: başlık, cevaplar ve düğme kartın ortasından 0,2 dp sapıyor. Dolu hâldeki antrenman kartı önceki ekran görüntüsüyle piksel piksel aynı. Kurulumdan geçiş kare kare yeniden kontrol edildi, giriş ve kayıt yollarıyla açıldı. Su ekleme, basılı tutma ve geri alma, "henüz hazır değil" mesajları, geri tuşu ve animasyonsuz kullanım denendi. Akıcılık emülatörde ölçülemedi, sürenin çoğu emülatörün grafik çevirisinde geçiyor; gerçek telefonda bakılmalı. DENENMEDİ: gerçek telefon, ekran okuyucu, yatay ekran, release derlemesi)
- Dokunulan dosyalar: `data/model/TodaySummary.kt`, `data/profile/`, `data/today/`, `di/ProfileModule.kt`, `di/TodayModule.kt`, `ui/home/home/` (Contract, ViewModel, Screen), `ui/main/MainScaffold.kt`, `ui/main/FiteraApp.kt`, `ui/components/DotChart.kt`, `ui/components/ModuleCard.kt`, `ui/components/WaterCard.kt`, `ui/components/WaterTankState.kt`, `ui/components/ScreenTransitions.kt`, `ui/components/FiteraIcons.kt`, `ui/navigation/AppDestinations.kt`, `ui/navigation/AppNavHost.kt`, `ui/onboarding/theme/ThemeScreen.kt`, `ui/auth/register/RegisterViewModel.kt`, `ui/theme/Color.kt`, `ui/theme/Theme.kt`, `util/PersonName.kt`, `res/values/strings.xml`, `docs/design/color-system.md`; testler: `src/test/.../data/today/InMemoryTodayRepositoryTest.kt`, `src/test/.../ui/home/home/HomeViewModelTest.kt`, `src/test/.../ui/components/DotChartTest.kt`, `src/test/.../ui/components/ModuleCardTest.kt`, `src/test/.../ui/components/WaterGridTest.kt`, `src/test/.../ui/components/WaterTankStateTest.kt`, `src/test/.../util/PersonNameTest.kt`, `src/test/.../ui/auth/register/RegisterViewModelTest.kt`

### Yemek fotoğrafı: kamera ve yükleme
- Seçim: **Uygulama içi kamera (CameraX).** Tasarımda kadraj halkası, flaş, kamera çevirme ve galeri butonu olan özel bir ekran var. Galeri için sistem Photo Picker kullanılır. Yüklemeden önce fotoğrafın uzun kenarı **1024 px'e** küçültülür, JPEG olarak yeniden kodlanır (EXIF ve konum bilgisi düşer). Fotoğraf kullanıcıya özel private bucket'a yüklenir.
- Durum: Öneri — onay bekliyor (1024 px, EXIF silme ve private saklama tasarımdaki analiz adımlarından alındı)
- Tarih: 07.12.2026
- Alternatifler: Sistem kamerası (`TakePicture`). Özel kadrajı ve ipucunu gösteremez.

### Barkod
- Seçim: Tarama için ML Kit barkod tarayıcı önerilir. **Barkoddan ürün besin değerinin hangi kaynaktan geleceği açık karar** (bkz. F/5).
- Durum: Açık
- Tarih: 07.12.2026
- Alternatifler: Kaydedilmedi

### AI geçidi
- Seçim: **Bütün AI çağrıları Supabase Edge Function üzerinden yapılır.** Edge Function kullanıcıyı JWT ile doğrular, gereken bağlamı (profil, son 5 antrenman) **sunucuda** veritabanından toplar, sağlayıcıyı çağırır ve tiplenmiş JSON döner. Üç kullanım var: koç sohbeti, program üretme, yemek fotoğrafı tanıma.
- Durum: Onaylı (geçit modeli). **Sağlayıcı: Açık.**
- Tarih: 07.12.2026
- Kurallar:
    - Yemek tanımada AI yalnızca **yemeği ve tahmini gramajı** döndürür. Kalori ve makrolar **Fitera besin tablosundan** hesaplanır (tasarımdaki "Gramaj AI'dan, değerler Fitera besin tablosundan" ifadesi). Düşük güvenli tahminler "Emin değilim" olarak işaretlenir.
    - Koç yanıtındaki antrenman kartı ("Programa kaydet") serbest metinden ayrıştırılmaz. Edge Function bunu yapılandırılmış alan olarak döndürür.
    - Edge Function adları ve istek/yanıt şemaları ilk AI batch'inde tanımlanır (`supabase.md` kurallarıyla).

### Hareket kütüphanesi ve animasyon
- Seçim: 57 hareket, 14 kas grubu (tasarımdan). Hareket verisi Supabase'de **salt okunur referans tablo** olarak tutulur ve cihaza çekilir. Çöp adam pozu/animasyonu Compose Canvas ile çizilir. Tempo ayarı (0,5× / 1× / 1,5×) animasyon süresini değiştirir.
- Durum: Öneri — onay bekliyor
- Tarih: 07.12.2026
- Not: Tasarımdaki atıf "poz kaynağı free-exercise-db (kamu malı)". Lisans ve poz verisinin biçimi kullanmadan önce **doğrulanmalı** (bkz. F).

### Yağ oranı hesabı
- Seçim: Mezura yöntemi **US Navy formülüyle istemcide** saf bir fonksiyonla hesaplanır (kadınlarda kalça ölçüsü de kullanılır). Ölçümler ve sonuç kaydedilir. "Akıllı tartı" ve "Kaliper" sekmeleri tasarımda var ama içerikleri yok (bkz. F/17).
- Durum: Öneri — onay bekliyor
- Tarih: 07.12.2026
- Alternatifler: Kaydedilmedi

### Health Connect
- Seçim: Adım ve uyku verisi Health Connect'ten okunur (Ana sayfa kartları). Hangi veri tiplerinin okunacağı ve kilo yazılıp yazılmayacağı **açık karar** (bkz. F/8).
- Durum: Açık
- Tarih: 07.12.2026

---

## E. Derleme

### Supabase anahtarlarının yapılandırılması
- Seçim: `SUPABASE_URL` ve `SUPABASE_PUBLISHABLE_KEY` değerleri `local.properties`'ten okunur ve `BuildConfig`'e yazılır. Debug ve release için ayrı Supabase projesi kullanılıp kullanılmayacağı **açık karar** (bkz. F/11).
- Durum: Onaylı (yöntem)
- Tarih: 07.12.2026
- Alternatifler: Kaydedilmedi

### Tarih/saat API'si
- Seçim: `java.time` kullanılır. minSdk 26'nın altındaysa core library desugaring açılır.
- Durum: Öneri — onay bekliyor
- Tarih: 07.12.2026
- Alternatifler: `SimpleDateFormat` / `Calendar`
- Sebep: Desugaring kapalıyken minSdk 26 altında `java.time` kullanılamaz; her mapper `SimpleDateFormat` ile yazılmak zorunda kalır. Bu, hata ve kod tekrarı üretir.

### Unit test altyapısı
- Seçim: **JUnit 4 (4.13.2) + `kotlinx-coroutines-test`, sürümü `kotlinx-coroutines-bom` 1.9.0 üzerinden (`testImplementation(platform(...))`). `Dispatchers.Main`, `com.fitera.app.testing.MainDispatcherRule` (JUnit 4 `TestWatcher`, varsayılan `StandardTestDispatcher`) ile değiştirilir. Effect'ler Turbine olmadan, `runTest` içinde `effect.first()` / `backgroundScope` ile toplanır. Test yardımcıları ve Fake'ler `src/test` altında tutulur.**
- Durum: Onaylı (kullanıcı kararı)
- Tarih: 08.12.2026
- Alternatifler: Turbine 1.2.1 — coroutines 1.10.2 çeker, test classpath'ini uygulamanın 1.9.0'ından ayırır; şimdilik eklenmedi. JUnit 5 — şablon JUnit 4 ile geldi, Android unit testlerinde ek eklenti ister. `testFixtures` — Fake'ler yalnızca unit testte gerekli olduğu sürece gereksiz; instrumented testte gerekirse yeniden değerlendirilir.
- Sebep: Uygulamada çözülen `kotlinx-coroutines-core` 1.9.0'dır (`:app:dependencies`); BOM, test kütüphanesini core ile aynı sürümde tutar ve core ileride yükselirse test de birlikte yükselir. Sürümler Maven Central metadata'sından doğrulandı.
- Not: ~~Şablondan gelen `ExampleUnitTest.kt` henüz silinmedi (5 dosya limiti); ayrı bir batch'te kaldırılır.~~ **Güncelleme (09.12.2026):** `ExampleUnitTest.kt` ve `ExampleInstrumentedTest.kt` silindi.
- Kod durumu: KOD HİZALANDI (`./gradlew :app:testDebugUnitTest` başarılı, `MainDispatcherRuleTest` geçti)
- Dokunulan dosyalar: `gradle/libs.versions.toml`, `app/build.gradle.kts`, `app/src/test/java/com/fitera/app/testing/MainDispatcherRule.kt`, `app/src/test/java/com/fitera/app/testing/MainDispatcherRuleTest.kt`

---

## F. Açık kararlar (iş başlamadan cevaplanmalı)

| # | Konu | Neyi bloklar |
|---|---|---|
| 1 | AI sağlayıcısı ve model | AI geçidi Edge Function'ları |
| 2 | ~~İlk kurulumun 1., 3. ve 4. adımları (tasarımda yok)~~ — kapandı (23.12.2026): kullanıcı prototipi onayladı (bkz. "İlk kurulum akışı"). Kalan: profil şeması (cevapların sunucuda saklanması) | ~~Onboarding~~, profil şeması |
| 3 | ~~Giriş yap~~ (yazıldı 17.12.2026, bkz. "Giriş ekranı") / şifremi unuttum / e-posta doğrulama ekranları | Auth akışı |
| 4 | ~~Sağlık verisi için açık rıza verilmezse davranış~~ — kapandı (17.12.2026): açık rıza kayıt için zorunlu (bkz. "Kayıt ve rıza (KVKK)") | Kayıt, senkron |
| 5 | Barkod → besin verisi kaynağı | Barkod sekmesi |
| 6 | Fitera besin tablosunun veri kaynağı ve lisansı | Beslenme, yemek tanıma |
| 7 | free-exercise-db lisansı ve poz veri biçimi | Hareket detayı |
| 8 | Health Connect veri tipleri (okuma/yazma) | Ana sayfa kartları, izinler |
| 9 | minSdk / targetSdk | Desugaring, Health Connect, kamera |
| 10 | Oturumun şifreli saklanması gerekli mi? | Oturum yönetimi |
| 11 | Debug/release için ayrı Supabase projesi | Derleme yapılandırması |
| 12 | ~~Yazı tipleri (ad, lisans)~~ — kapandı (10.12.2026): display Archivo, arayüz Inter (bkz. "Marka display fontu", "Arayüz fontu") | Tipografi (bkz. `typography-system.md`) |
| 13 | Grafit ve Adaçayı temalarının yüzey/metin renkleri (tasarımda yalnızca renk örnekleri var) ve Kum temasının ~~modül ve mercan~~ (kapandı 25.12.2026, bkz. `color-system.md` §3.3), başarı, makro ve kas vurgusu renkleri | Tema token'ları (`color-system.md`) |
| 14 | ~~Su takibinin veri kaynağı (elle giriş mi?)~~ — kapandı (25.12.2026): elle girilir (bkz. "Ana sayfa"). Kalan: kalıcı kayıt | ~~Ana sayfa "Su" kartı~~, su tablosu |
| 15 | Uygulama içi dil değiştirme API'si (per-app language) | Profil → Dil, lokalizasyon |
| 16 | ~~Yeni adla güncellenmiş tasarım~~ (PDF güncellendi, 09.12.2026). ~~"Fitera" logosunun vektör/SVG varlığı~~ (ekran 1 görselinden yeniden çizildi, 10.12.2026; bkz. "Vektör logo"). Kalan: tasarımcının asıl logo dosyası gelirse onunla değiştirmek | Logo varlıkları |
| 17 | "Akıllı tartı" ve "Kaliper" sekmelerinin içeriği (tasarımda yok) | Yağ oranı ekranı |
| 18 | Android 12+ sistem splash'i (SplashScreen API): kullanılacak mı, ikon/zemin ne olacak | Uygulama açılışı, `themes.xml` |
| 19 | Ekran yönü: uygulama dikeye kilitlensin mi? Tasarım yalnızca dikey (bkz. "İlk kurulum akışı" → Bilinen sınırlar) | `AndroidManifest.xml`, yan durumdaki görünüm |