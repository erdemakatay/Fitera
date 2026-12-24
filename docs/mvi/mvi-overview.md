# Fitera — MVI Mimarisi (Genel Bakış)

> Fitera'da MVI (Model–View–Intent) mimarisinin **tek doğruluk kaynağıdır**. Yeni bir ekran MVI ile yazılırken buradaki prensipler, veri akışı ve katman sorumlulukları **zorunludur**.
> Sözleşme kuralları: [mvi-contracts.md](mvi-contracts.md) · ViewModel ve UI bağlama: [mvi-viewmodel-rules.md](mvi-viewmodel-rules.md) · Karar geçmişi: [../decisions.md](../decisions.md)
>
> **Referans implementasyon:** Açılış ekranı `ui/auth/splash/` (`SplashContract.kt`, `SplashViewModel.kt`, `SplashScreen.kt`, test: `SplashViewModelTest.kt`) ve kök navigasyon `ui/navigation/AppNavHost.kt` (10.12.2026). Repository, `UiText` ve hata akışı içermediği için bu kısımlarda bu üç dokümandaki örnekler referans olmaya devam eder; bunları ilk kullanan ekran buraya eklenir.

---

## 1. Temel kural

> Her ekran üç parçadan oluşur: **State** (durum), **Intent** (kullanıcı niyeti) ve **Effect** (tek seferlik olay). Veri akışı **tek yönlüdür**: UI yalnızca Intent yayar, ViewModel State üretir ve Effect gönderir. UI iş mantığı çalıştırmaz ve durum sahibi olmaz.

---

## 2. Veri akışı (tek yönlü, offline-first)

```
Kullanıcı etkileşimi
        │  onIntent(Intent)
        ▼
   ViewModel ──(viewModelScope)──► Repository (interface)
        ▲                               │
        │ Flow<Model> (Room'dan sürekli) │ yazma: önce Room → senkron kuyruğu
        │                               ▼
        │                       LocalDataSource (Room)  ◄── SyncWorker ──► RemoteDataSource (Supabase)
        │
   _uiState.update { ... }            _effect.send(...)
        ▼                                   ▼
   StateFlow<UiState>              Channel<Effect> (tek seferlik)
        │ collectAsStateWithLifecycle()     │ receiveAsFlow()
        ▼                                   ▼
   <Screen>Screen (stateless)       <Screen>Route → LaunchedEffect
```

- **State:** Sürekli gözlemlenen, immutable, tekil durum. `StateFlow` ile yayılır.
- **Effect:** Bir kez tüketilen olay (navigasyon, snackbar, launcher başlatma). `Channel` + `receiveAsFlow()` ile yayılır, **asla State içinde tutulmaz.**
- **Intent:** UI'dan ViewModel'e giden tek kanal. Tek giriş noktası `onIntent(...)`.
- **Offline-first:** Okumalar Room'dan `Flow` olarak gelir. ViewModel bu akışı dinleyip state'e yansıtır. Ağ çağrısı ekranın açılmasını **bloklamaz**. Yalnızca sunucu gerektiren işlemler (AI çağrısı, fotoğraf yükleme, giriş) doğrudan uzak kaynağa gider.

---

## 3. Katman sorumlulukları

| Katman | Sorumluluk | Yapamayacağı |
|---|---|---|
| **UI — Screen** | Stateless çizim, Intent yayma | İş mantığı, repository çağrısı, state sahipliği |
| **UI — Route** | ViewModel'i alma, state toplama, Effect tüketme, navigasyon lambdalarını çağırma, Android launcher'larını kurma | İş mantığı |
| **ViewModel** | Intent işleme, state üretme, Effect gönderme, repository orkestrasyonu | Android/Compose/Context bağımlılığı, navigasyon API'si, `String` kullanıcı metni |
| **Repository** | Yerel + uzak kaynağı tek arayüzde birleştirme, `Flow<Model>` sunma, senkron işaretleme | UI/ViewModel bağımlılığı, Supabase tipini dışarı sızdırma |
| **DataSource** | Room DAO (yerel) ve Supabase (uzak) erişimi | İş kuralı |
| **Mapper** | `Dto ↔ Entity ↔ Model` dönüşümü | Ağ/DB çağrısı |
| **DI (Module)** | Bağlama (`@Binds` / `@Provides`) | İş mantığı |

---

## 4. Paket ve dosya yapısı

Bir `<feature>` / `<screen>` için zorunlu yerleşim:

```
com.fitera.app/
├── ui/<feature>/<screen>/
│   ├── <Screen>Contract.kt     // UiState + Intent + Effect (tek dosya)
│   ├── <Screen>ViewModel.kt    // @HiltViewModel
│   └── <Screen>Screen.kt       // <Screen>Route (stateful) + <Screen>Screen (stateless)
├── data/<feature>/
│   ├── <X>Repository.kt        // interface
│   ├── <X>RepositoryImpl.kt    // gerçek implementasyon (@Inject constructor)
│   └── Fake<X>Repository.kt    // şema hazır değilken (bkz. §6)
├── data/local/…                // Room entity + DAO
├── data/remote/…               // <X>RemoteDataSource + dto
├── data/mapper/<X>Mapper.kt
├── data/model/<X>.kt
└── di/<X>Module.kt             // @Module @InstallIn(SingletonComponent::class) @Binds
```

Örnek feature/screen eşlemesi (tasarımdan):

| Feature | Ekranlar |
|---|---|
| `auth` | `splash`, `intro`, `register` (giriş ekranı tasarımda yok) |
| `onboarding` | `aboutyou` (cinsiyet, doğum yılı, boy, kilo), `goal` (hedef, seviye, çalışma yeri), `schedule` (haftalık plan), `limitations` (dikkat edilecek bölgeler), `theme` (tema seçimi) |
| `home` | `home` |
| `workout` | `program`, `library`, `programeditor`, `aiprogram`, `session` (aktif antrenman), `exercise` (poz/animasyon) |
| `coach` | `chat` |
| `nutrition` | `diary`, `camera`, `analysis`, `mealresult` |
| `progress` | `progress`, `profile`, `bodyfat` |

> Bu eşleme öneridir. Paket adları ilk ilgili batch'in planında kesinleşir.

**Alt bileşen istisnası:** Kendi rotası olmayan, bir ekranın içinden açılan diyalog/sheet (ör. "Bu öğüne ekle" sheet'i), kendi Contract + ViewModel'ine sahipse ana ekranın paketinde `<Name>Contract.kt` / `<Name>ViewModel.kt` / `<Name>Sheet.kt` (veya `Dialog.kt`) olarak yaşar. Sonucunu bir callback ile ana ekranın Intent'ine geri verir.

**Durumsuz kap istisnası:** Gerçekten durumu olmayan kaplar (ör. alt menüyü barındıran `MainScaffold`) için boş Contract/ViewModel **üretilmez**. Kaba state girdiği anda üçlü kurulur.

---

## 5. Dependency Injection (Hilt)

- Uygulama sınıfı `FiteraApplication` `@HiltAndroidApp` ile işaretlenir ve `AndroidManifest`'te `android:name` ile bağlanır.
- `MainActivity` `@AndroidEntryPoint` ile işaretlenir.
- ViewModel, Compose'a `hiltViewModel()` ile alınır (paket yolu için bkz. `decisions.md` → "ViewModel enjeksiyonu").
- `SupabaseClient`, `RoomDatabase`, DAO'lar ve `DataStore` `@Provides @Singleton` ile sağlanır. Repository'ler `@Binds` ile bağlanır.

---

## 6. Şema henüz hazır değilken (Fake repository)

Supabase tablosu ya da Edge Function henüz migration olarak yoksa (AGENTS §2.2 — uydurmak yasak):

- Repository **interface** olarak tanımlanır. Interface yalnızca `data/model` tiplerini kullanır.
- Geçici `Fake<X>Repository` yazılır. Bellekte `MutableStateFlow` tutar, ağ davranışını `delay(...)` ile taklit eder.
- Şema migration'ı onaylanıp uygulandığında **yalnızca** `<X>RepositoryImpl` yazılır ve `di/<X>Module.kt`'deki `@Binds` hedefi değiştirilir. ViewModel ve Contract **değişmez**.
- **Fake release'e çıkmaz.** `@Binds` hedefi hâlâ Fake olan bir özellik release derlemesine dahil edilmez; Fake'in kalıcı yeri ViewModel testleridir.
- **İstisna — `InMemory<X>Repository`:** Ekranın tek işi kullanıcının kendi cevabını tutmaksa (ör. `InMemoryOnboardingRepository`) ağ taklidi yapan bir Fake yerine, cevabı uygulama açıkken bellekte tutan bu sınıf bağlanır. Sahte değer üretmez, gecikme taklit etmez. Release kuralı aynıdır: kalıcı kayıt gelmeden yayına çıkılmaz (bkz. `decisions.md` → "İlk kurulum akışı").
- **AI alanı döndüren Fake sahte değer üretmez** (AGENTS §2.2): kalori, gramaj, koç yanıtı gibi alanlar için sabit/rastgele değer değil, "değer yok" durumu (`null` / boş liste) döner; UI bunu açıkça gösterir.
- Ekran dosyalarına `@Preview` yazılmaz (AGENTS §4.5); ekranlar emülatörde/cihazda kontrol edilir.