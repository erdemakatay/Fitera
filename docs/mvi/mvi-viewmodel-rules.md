# Fitera — ViewModel ve UI Bağlama Kuralları

> ViewModel, UI bağlama (Route/Screen) ve DI için **tek doğruluk kaynağıdır**.
> Sözleşme: [mvi-contracts.md](mvi-contracts.md) · Genel akış: [mvi-overview.md](mvi-overview.md)

---

## 1. Temel kural

> ViewModel'in UI ile tek temas noktası `fun onIntent(intent: <Screen>Intent)`'tir. State `StateFlow`, Effect `Channel` ile dışarı açılır. İkisinin de mutable hâli **private** tutulur. ViewModel içinde **Android/Compose/Context bağımlılığı bulunmaz.**

---

## 2. ViewModel iskeleti

```kotlin
@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _effect = Channel<RegisterEffect>(Channel.BUFFERED)
    val effect: Flow<RegisterEffect> = _effect.receiveAsFlow()

    fun onIntent(intent: RegisterIntent) {
        when (intent) {
            is RegisterIntent.NameChanged -> updateForm { it.copy(name = intent.value) }
            is RegisterIntent.EmailChanged -> updateForm { it.copy(email = intent.value, emailError = null) }
            is RegisterIntent.PasswordChanged -> updateForm { it.copy(password = intent.value, passwordError = null) }
            is RegisterIntent.TogglePasswordVisibility -> _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            is RegisterIntent.TermsToggled -> updateForm { it.copy(termsAccepted = intent.accepted) }
            is RegisterIntent.HealthConsentToggled -> updateForm { it.copy(healthConsentGiven = intent.given) }
            is RegisterIntent.Submit -> submit()
            is RegisterIntent.GoogleSignInClicked -> sendEffect(RegisterEffect.LaunchGoogleSignIn)
            is RegisterIntent.GoogleCredentialReceived -> signInWithGoogle(intent.idToken)
            is RegisterIntent.LoginClicked -> sendEffect(RegisterEffect.NavigateToLogin)
            is RegisterIntent.BackClicked -> sendEffect(RegisterEffect.NavigateBack)
        }
    }

    private fun sendEffect(effect: RegisterEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}
```

---

## 3. Zorunlu kurallar

1. `@HiltViewModel` + `@Inject constructor`. Bağımlılıklar `private val` olarak alınır ve **repository arayüzleridir** (Impl değil).
2. `MutableStateFlow` private'tır, dışarıya `asStateFlow()` ile açılır.
3. Effect'ler `Channel(Channel.BUFFERED)` ile private tutulur, dışarıya `receiveAsFlow()` ile açılır.
4. Tek giriş noktası `onIntent(...)`. `when` **bütün** Intent dallarını kapsar (exhaustive) ve dallar `is ...` biçiminde yazılır. `onIntent` dışında public fonksiyon **yoktur**.
5. Asenkron iş `viewModelScope.launch { ... }` içinde, repository üzerinden yapılır.
6. **Yasak:** ViewModel içinde `Context`, `View`, `@Composable`, `Activity`, `NavController`, `Uri.parse` gibi Android API'leri ve Supabase/Room tipleri.
7. State yalnızca `_uiState.update { it.copy(...) }` ile güncellenir (atomik).
8. Kullanıcı metni `UiText` ile üretilir, `String` literal yazılmaz.

---

## 4. Türetilen alanlar

Türetilen alanlar ("Kayıt ol" butonunun aktifliği gibi) ilgili alan her değiştiğinde yeniden hesaplanır. Türetme tek bir yardımcıda toplanır:

```kotlin
private fun updateForm(transform: (RegisterUiState) -> RegisterUiState) {
    _uiState.update { current ->
        val updated = transform(current)
        updated.copy(isSubmitEnabled = updated.isFormValid())
    }
}

private fun RegisterUiState.isFormValid(): Boolean =
    name.isNotBlank() &&
        email.isNotBlank() &&
        password.length >= MIN_PASSWORD_LENGTH &&  // tasarım: "En az 8 karakter"
        termsAccepted

private companion object {
    const val MIN_PASSWORD_LENGTH = 8
}
```

> Sağlık rızasının (`healthConsentGiven`) kaydı engelleyip engellemediği açık karardır (`decisions.md` → F/4). Karar verilene kadar bu örnekte form geçerliliğine **dahil edilmemiştir**.

---

## 5. Asenkron akış

### 5.1 Tek seferlik işlem (gönderme)

- İşlem başlarken/biterken `isLoading` güncellenir. Çift gönderim erken `return` ile engellenir.
- Repository `Result<T>` döner. Hata data katmanında zaten `AppError`'a indirgenmiştir (`AppError` bir `Exception` alt sınıfıdır). ViewModel'deki `toAppError()` yalnızca bunu güvenli biçimde açar (beklenmeyen bir tip gelirse `AppError.Unknown` döner). Sonra `ErrorMessages` ile `UiText`'e çevrilir.

```kotlin
private fun submit() {
    val state = _uiState.value
    if (!state.isSubmitEnabled || state.isLoading) return
    viewModelScope.launch {
        _uiState.update { it.copy(isLoading = true) }
        val result = authRepository.signUp(
            name = state.name.trim(),
            email = state.email.trim(),
            password = state.password,
            healthConsentGiven = state.healthConsentGiven,
        )
        _uiState.update { it.copy(isLoading = false) }
        result
            .onSuccess { _effect.send(RegisterEffect.NavigateToOnboarding) }
            .onFailure { error ->
                _effect.send(RegisterEffect.ShowMessage(error.toAppError().toUiText(ErrorContext.REGISTER)))
            }
    }
}
```

### 5.2 Sürekli veri (offline-first okuma)

Room'dan gelen `Flow` `init` içinde **bir kez** dinlenir ve state'e yansıtılır. Ağ tazelemesi ayrı bir Intent'tir (`Refresh`) ve ekranı bloklamaz. **Senkronu yalnızca `SyncWorker` yapar**: ViewModel senkron kodu çalıştırmaz, repository üzerinden WorkManager'a hemen çalışacak bir iş kuyruğa attırır ve bitmesini bekler. Böylece tek bir senkron yolu olur:

```kotlin
init {
    workoutRepository.observeWeekProgram()
        .onEach { program -> _uiState.update { it.copy(program = program, isLoading = false) } }
        .launchIn(viewModelScope)
}

fun onIntent(intent: WorkoutIntent) {
    when (intent) {
        is WorkoutIntent.Refresh -> refresh()
        // ...
    }
}

private fun refresh() {
    if (_uiState.value.isRefreshing) return
    viewModelScope.launch {
        _uiState.update { it.copy(isRefreshing = true) }
        workoutRepository.requestSync()  // SyncWorker'ı kuyruğa atar ve bitişini bekler; hata sessizdir, yerel veri zaten ekranda
        _uiState.update { it.copy(isRefreshing = false) }
    }
}
```

- Birden fazla kaynak `combine(...)` ile tek state'e indirgenir.
- Bir ekranın kritik ve ikincil verisi ayrılır: kritik veri yoksa tam ekran hata gösterilir, ikincil verinin hatası sessizce yok sayılır.

### 5.3 Süre ve sayaçlar

Dinlenme sayacı ve antrenman süresi ViewModel'de coroutine ile sayılır. Sayaç **başlangıç zamanından hesaplanır** (`now - startedAt`), her tick'te bir azaltılmaz. Böylece süreç arka plana atıldığında kayma olmaz. Bitiş anı Effect'tir (titreşim/ses).

---

## 6. UI bağlama: Route + Screen

İki composable zorunludur:

- **`<Screen>Route`** (stateful): ViewModel'i `hiltViewModel()` ile alır, state'i `collectAsStateWithLifecycle()` ile toplar ve Effect'leri `LaunchedEffect` içinde tüketir. Navigasyon lambdalarını ve Android launcher'larını (`rememberLauncherForActivityResult`) burada kurar. **Tek MVI köprüsü burasıdır.**
- **`<Screen>Screen`** (stateless): Yalnızca `state: <Screen>UiState` ve `onIntent: (<Screen>Intent) -> Unit` alır (gerekirse `snackbarHostState` ve `modifier`). Preview edilebilir olmalıdır.

```kotlin
@Composable
fun RegisterRoute(
    onNavigateToOnboarding: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    // LaunchedEffect(Unit) bir kez başlar; recomposition'da gelen yeni lambdaları görmesi için güncel referans tutulur
    val currentOnNavigateToOnboarding by rememberUpdatedState(onNavigateToOnboarding)
    val currentOnNavigateToLogin by rememberUpdatedState(onNavigateToLogin)
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)

    LaunchedEffect(Unit) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is RegisterEffect.NavigateToOnboarding -> currentOnNavigateToOnboarding()
                is RegisterEffect.NavigateToLogin -> currentOnNavigateToLogin()
                is RegisterEffect.NavigateBack -> currentOnNavigateBack()
                is RegisterEffect.LaunchGoogleSignIn -> { /* Credential Manager → sonuç: GoogleCredentialReceived */ }
                is RegisterEffect.ShowMessage -> snackbarHostState.showSnackbar(effect.message.asString(context))
            }
        }
    }

    RegisterScreen(
        state = uiState,
        onIntent = viewModel::onIntent,
        snackbarHostState = snackbarHostState,
        modifier = modifier,
    )
}
```

> `LaunchedEffect` composable bağlamı dışında çalıştığı için `UiText`'in `Context` alan bir `asString(context)` sürümü de `ui/components/UiTextExt.kt`'de bulunur (bkz. `mvi-contracts.md §6`).

**Kurallar:**

- `<Screen>Screen` içinde ViewModel referansı, repository çağrısı ya da iş mantığı **yasaktır**. Geri dahil bütün aksiyonlar `onIntent(...)` üzerinden gider.
- Navigasyon, Route'a dışarıdan verilen lambdalarla yapılır. ViewModel navigasyonu bilmez.
- Leaf composable'ların kendi küçük callback'leri (ör. `SetRow(onWeightChange = ...)`) serbesttir. Kural yalnızca üst stateless gövdeye uygulanır.
- `@Preview`, stateless gövdeyi Hilt olmadan, sabit bir `<Screen>UiState(...)` ile ve `FiteraTheme` içinde render eder. Uygulamada 4 tema olduğu için önemli ekranlarda en az Onyx ve Kum önizlemesi bulunur.

---

## 7. DI modülü (repository bağlama)

```kotlin
@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {
    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository
}
```

- Implementasyon `@Inject constructor` ile enjekte edilebilir olmalıdır.
- Şema hazır değilken hedef `FakeAuthRepository` olur. Gerçek implementasyon gelince yalnızca `@Binds` hedefi değişir.
- `SupabaseClient` ve Room nesneleri `@Provides` ile ayrı modüllerde (`SupabaseModule`, `DatabaseModule`) sağlanır.

---

## 8. Test

- ViewModel testleri Fake repository ile yazılır. `Dispatchers.Main` test dispatcher'ıyla değiştirilir.
- State, `uiState.value` ile, Effect'ler `effect` akışından toplanarak doğrulanır.
- Her türetilen alanın (`isSubmitEnabled` vb.) en az bir pozitif ve bir negatif testi olur.