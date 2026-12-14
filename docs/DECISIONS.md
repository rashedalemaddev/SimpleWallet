# Engineering Decisions

Each entry records what was decided, which alternatives were considered, why this option was picked, and what it costs.

---

## 1. Result type: our own `Outcome<T, E>`

```kotlin
sealed interface Outcome<out T, out E> {
    data class Success<out T>(val value: T) : Outcome<T, Nothing>
    data class Failure<out E>(val error: E) : Outcome<Nothing, E>
}
```

**Decision.** Use cases and repositories return `Outcome<T, E>` with a typed, sealed error such as `LoginError` or `WalletError`.

**Alternatives considered**
- **Arrow `Either`.** Powerful, with `map`, `flatMap` and `either { }` blocks. It is a large functional library, though, and we would use about 1% of it. The brief asks for "less is more", and a reviewer would have to know Arrow to read the code.
- **Kotlin `Result<T>`.** Built in, but the error is always a `Throwable`. We would lose typed errors, `when` could not check that every case is handled, and expected cases such as "invalid credentials" would be modelled as exceptions.
- **Throwing exceptions.** The compiler does not force callers to handle them, and exceptions should be kept for unexpected failures, not for normal business results.

**Why.** A few lines of code give typed errors, exhaustive `when` and no dependency. The `out` variance plus `Nothing` lets `Success(x)` be used wherever any `Outcome<T, E>` is expected.

**Cost.** No ready-made combinators. Only what the code needs exists: `outcomeOf` (see 20) and the `Outcome → UiState` mapping (see 22).

---

## 2. Money: `BigDecimal` + `java.util.Currency`

**Decision.** A `Money(amount: BigDecimal, currency: Currency)` value type.

**Alternatives.** `Double` (binary floating point, so 0.1 + 0.2 ≠ 0.3 and balances drift); `Long` minor units (exact, but needs a scale per currency and makes the code harder to read); a money library such as JSR-354 (a dependency for three currencies).

**Why.** Exact decimal arithmetic, and the currency travels with the amount, so two currencies cannot be mixed by mistake.

**Cost.** More verbose than plain numbers. `BigDecimal.equals` depends on scale (`12450.0` ≠ `12450.00`), and `Money` is a data class, so its equality does too. Amounts are always created from two-decimal strings, so the scale is consistent today; a production type would normalise the scale to `Currency.defaultFractionDigits` or compare with `compareTo`.

---

## 3. The 30-day rule lives in a use case, and the repository takes `from: Instant`

**Decision.** `GetAccountStatementUseCase` loads the account, works out `from` (start of the day 30 days ago, in the clock's zone: `LocalDate.now(clock).minusDays(30).atStartOfDay(clock.zone)`), calls `WalletRepository.getTransactions(accountId, from)` and sorts the result newest first. It does not filter a second time.

**Alternatives.** Filtering in the ViewModel (business logic in presentation); filtering in the repository or the mock (the rule would be hidden in the data layer and duplicated for every data source); fetching everything and filtering in the use case (does not scale, and a real backend would send too much data).

**Why.** The business rule has one home that can be tested, while the data source can still filter on the server, as a real API with a `from` query parameter would. The same contract later supports pagination.

**Cost.** Each data source must respect `from`. `MockWalletRemoteDataSourceTest` checks the mock does; `FakeWalletRepository` records every `from` it receives, so `GetAccountStatementUseCaseTest` asserts the exact boundary and the ordering.

---

## 4. Time: an injected `java.time.Clock`

**Decision.** Date logic receives a `Clock` rather than calling `Instant.now()`.

**Alternatives.** A custom `TimeProvider` interface (reinvents what the JDK already has); calling `now()` directly (tests then depend on the day they run).

**Why.** Tests are deterministic. They use a fixed clock in `Asia/Dubai` so that the local date and the UTC date differ, which shows that the window follows the user's time zone.

**Cost.** One more constructor parameter.

---

## 5. Mock data generated relative to the clock

**Decision.** `MockWalletRemoteDataSource` builds transactions as "N days before now" from the injected clock, and includes some entries older than 30 days on purpose. Balances are computed backwards from the current balance, so every `balanceAfter` agrees with the amounts. The SGD account only has old transactions, so the empty state is reachable in the app. Both mock data sources run on an injected `CoroutineDispatcher` with a short `delay`, so loading states are real and tests control time.

**Alternatives.** A static JSON file in `assets/`, which looks closer to a real API, but with fixed dates the statement would be empty a month after submission, and parsing it would need either a JSON library or hand-written `org.json` code.

**Why.** The app always shows realistic data and visibly proves the filter works.

**Cost.** The data is written in Kotlin rather than in a data file.

---

## 6. Only a mock remote data source: no local or cache layer

**Decision.** One `WalletRemoteDataSource` interface with `MockWalletRemoteDataSource`, and `AuthRemoteDataSource` with `MockAuthRemoteDataSource`. They return DTOs shaped like API payloads (amounts as decimal strings, ISO currency codes, epoch millis), which mapper extension functions turn into domain models.

**Alternatives.** Adding a `LocalDataSource` with Room and a cache-first repository now.

**Why.** The brief says not to build future features and to avoid unnecessary abstraction. The repository is where a cache would be added later, without changes to the domain or the UI.

**Cost.** No offline support.

---

## 7. Dependency injection: manual `AppContainer`

**Decision.** A plain `AppContainer`, created in `WalletApplication`, builds the object graph. ViewModels are created with the official `viewModelFactory { initializer { } }`.

**Alternatives.** Hilt (annotation processing, generated code and a longer build, which is a lot for three screens); Koin (runtime DI, so wiring errors show up at runtime and it adds a dependency).

**Why.** The graph is small. All the wiring is visible in one file, and it doubles as the composition root.

**Cost.** Manual wiring grows with the app. I would switch to Hilt once there are several modules or scoped graphs.

---

## 8. Networking and storage libraries left out on purpose

**Decision.** No Retrofit, OkHttp, Room, DataStore or JSON library.

**Why.** There is no network and nothing sensitive to persist. Each of these would be a dependency with no job to do. The README Trade-offs section names the library I would add for each future need.

---

## 9. Session: in memory only

**Decision.** `InMemorySessionRepository` exposes the signed-in user as a `StateFlow<User?>`. Logout clears it, and navigation reacts by returning to login with the back stack cleared (see 21).

**Alternatives.** DataStore, or EncryptedSharedPreferences / Keystore-backed storage for a token.

**Why.** The brief says not to store sensitive data unnecessarily, and a mock login has no real token. Keeping nothing on disk is the safest option.

- **Why not persist a logged-in flag.** Storing a plain boolean such as `isLoggedIn` in DataStore without a real token would be fake security: anyone who changes the flag is "logged in". In production, the persisted session is the Keystore-encrypted refresh token, not a flag.
- **Lifetime.** The session lives in `InMemorySessionRepository`, which the application-scoped `AppContainer` (held by `WalletApplication`) creates once. It therefore survives configuration changes and backgrounding, and ends only when the process dies or the user logs out.

**Cost.** Killing the app logs the user out. With a real token, I would store it encrypted with the Android Keystore.

---

## 10. Errors: sealed domain types, mapped to string resources in the UI

**Decision.** `LoginError` and `WalletError` are sealed types. The UI maps them to `@StringRes` with extension functions.

**Alternatives.** Returning message strings from the domain (mixes presentation into business logic and blocks localisation); error codes as `Int` or `String` (no exhaustiveness check).

**Why.** Typed, exhaustive and localisable. The domain stays free of UI concerns.

---

## 11. UI state: one immutable state per screen, plus a shared `StateContent`

**Decision.** Each ViewModel exposes one immutable state through a `StateFlow`. The dashboard and statement use the generic `UiState<T>`, and a single `StateContent` composable renders Loading, Empty, Error (with retry) and Success. Login is a form, so it has its own `LoginUiState` (email, loading, error) and shows loading and errors inline.

**Alternatives.** Several separate flows per screen (states can contradict each other); an MVI framework such as Orbit or Mavericks (a dependency and new concepts for three screens).

**Why.** One source of truth per screen, with no impossible state combinations and no duplicated handling of loading and error across screens.

---

## 12. Compose structure: stateful `Route` + stateless `Screen`

**Decision.** `XxxRoute` gets the ViewModel and collects state with `collectAsStateWithLifecycle()`. `XxxScreen(state, callbacks)` is pure UI.

**Why.** Screens can be previewed in every state (and UI-tested) without a ViewModel. Collection is lifecycle-aware, so no work is done while the screen is not visible. ViewModels are never passed down the tree.

---

## 13. Tests: hand-written fakes instead of a mocking library

**Decision.** Fakes implement the real interfaces. Tests use JUnit and `kotlinx-coroutines-test` only.

**Alternatives.** MockK or Mockito (concise, but tests then check how the code is called rather than what it does, and they add a dependency); Turbine for flows (useful, but `StateFlow.value` checks are enough here).

**Why.** Tests check behaviour, fakes are reused across tests, and there is no extra dependency. Recording fakes (`FakeWalletRepository` captures every `from`, `FakeAuthRepository` every `Credentials`) still let tests check the contract. Simple real classes such as `InMemorySessionRepository` are used directly.

---

## 14. Currency symbols: an explicit map for the supported currencies

**Decision.** In `MoneyFormatter`, `NumberFormat` handles grouping, decimals and where the symbol goes. A small map supplies `$`, `€` and `S$`, falling back to `Currency.getSymbol(locale)`.

**Why.** Symbol data differs between the desktop JVM (where unit tests run) and Android, and between locales. SGD can come out as "SGD" or "$" instead of "S$". The map makes the output the same everywhere, so the tests match the device.

**Cost.** A new currency needs one map entry if its default symbol is unclear.

---

## 15. Password field: `OutlinedSecureTextField`

**Decision.** Material 3's `OutlinedSecureTextField` rather than the deprecated `PasswordVisualTransformation`, with `TextObfuscationMode.Hidden` and `KeyboardType.Password` (autocorrect off). Its `TextFieldState` is held by `LoginViewModel`; the password is not part of `LoginUiState`.

**Alternatives.** Keeping `PasswordVisualTransformation` with a suppressed deprecation warning; `rememberTextFieldState()` in the composable.

A trailing eye icon toggles `textObfuscationMode` between `Hidden` and `Visible`. The toggle state is a Boolean in `rememberSaveable`, never the password, and it starts hidden. Copy and cut stay blocked in both modes: `BasicSecureTextField` wraps its content in `DisableCutCopy` whatever the obscuration mode (checked in the Compose foundation 1.13.1 bytecode).

**Why.** It is the current API, hides the input by default (not even the last typed character is shown briefly), and blocks copy and cut, which is a small but real security gain. The toggle lets users check what they typed, a standard usability aid, without weakening those protections. The state holder is a plain `TextFieldState`, deliberately not saved to `SavedStateHandle`, because `rememberTextFieldState()` would write the password into the saved instance state. The ViewModel clears it after a successful login.

**Cost.** The ViewModel holds a Compose foundation type, and the screen reports password edits with a `snapshotFlow` so the ViewModel can clear the error.

---

## 16. Screenshot protection: `FLAG_SECURE` on the wallet routes

**Decision.** `FLAG_SECURE` is set while the dashboard or a statement is showing, in every build type. `WalletNavHost` decides it from the current route and applies it through one `SecureWindowEffect`. The login screen does not set it.

**Alternatives.** Each screen adding and clearing the flag itself (during the dashboard → statement transition the dashboard's cleanup would clear the flag after the statement set it); setting it for the whole activity.

**Why.** Balances should not appear in screenshots, screen recordings or the recent-apps view. One route-based decision has no ordering problems.

**Cost.** Screenshots of the wallet screens cannot be taken from the device, including for documentation.

---

## 17. Manifest: least privilege

**Decision.** No `INTERNET` permission, `allowBackup="false"` with exclude-all backup (Android 11) and data-extraction (Android 12+) rules, and only the launcher activity exported. The merged release manifest was checked for permissions or components added by libraries: AndroidX adds `ProfileInstallReceiver` (exported, protected by `android.permission.DUMP`) and a signature-level `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`.

**Why.** The app does not use the network or store sensitive data, so it asks for nothing it does not need.

---

## 18. One Gradle module with feature packages

**Decision.** One `app` module, organised as `feature/auth`, `feature/wallet` and `core`.

**Alternatives.** Multi-module (`:core`, `:feature:auth`, `:feature:wallet`), which the compiler would enforce and which builds faster at scale.

**Why.** For two features, modules add Gradle setup without real benefit. Package boundaries plus the dependency rule keep the structure clean, and the packages already line up with a future module split.

**Cost.** The compiler does not enforce the layer boundaries. Review and naming do.

---

## 19. Build: newest versions supported by stable Android Studio, Java 17 bytecode

**Decision.** The newest versions that the current stable Android Studio (Rabbit 3, 2026.2.3) supports: Gradle 9.9.4 (wrapper pinned with a SHA-256 checksum; AGP 9.5 needs 9.6.0 or newer), AGP 9.5.3 with its built-in Kotlin support, Kotlin 2.4.21 through the Compose compiler plugin, and current AndroidX. Kotlin 2.5.0 (released 2 Dec 2026) is not yet listed in Google's Kotlin/AGP support table, so the project stays on 2.4.x; `app/lint.xml` stops Lint from flagging that one deliberate choice. These AndroidX releases require compileSdk 37.1 or newer, so compileSdk is 37.2 and targetSdk 37; minSdk stays 30. Java and Kotlin both target Java 17 bytecode (`compileOptions` and `compilerOptions.jvmTarget`), with no `jvmToolchain`, so the build runs on any JDK 17 or newer, including the JDK bundled with Android Studio, without needing an exact JDK 17 installed or a toolchain resolver. All versions are in `gradle/libs.versions.toml`. No alpha, beta or RC versions.

**Why.** Anyone can open and build the project with the current stable Android Studio from a clean checkout, and no deprecated APIs or outdated template settings (`composeOptions`, Java 1.8) are carried over. The API 37.2 SDK needs AGP 9.4.0 or newer, and AGP 9.5 supports API levels up to 37.

**Cost.** Reviewers need Android Studio Rabbit 2 (2026.2.2) or newer, the first release that supports AGP 9.5. Gradle downloads the SDK platform if it is missing and the licences are accepted.

---

## 20. Exceptions become typed errors at the data boundary: `outcomeOf`

**Decision.** Repositories wrap data-source calls in `outcomeOf(mapError) { ... }`, which returns `Outcome.Success` or maps the exception to a domain error (`InvalidCredentialsException` → `LoginError.InvalidCredentials`, `AccountNotFoundException` → `WalletError.AccountNotFound`, anything else → `Unexpected`). It rethrows `CancellationException`.

**Alternatives.** A `try`/`catch` in every repository method; `runCatching`, which also catches `CancellationException` and breaks structured concurrency.

**Why.** One place for exception handling, no duplicated `try`/`catch`, and cancellation keeps working.

---

## 21. Navigation follows the session

**Decision.** `WalletNavHost` collects `SessionRepository.currentUser`. Signing in navigates from login to the dashboard; signing out returns to login with the back stack cleared (`popUpTo(graph) { inclusive = true }`). Routes are `login`, `dashboard` and `statement/{accountId}`; `StatementViewModel` reads `accountId` from `SavedStateHandle`.

**Alternatives.** Login and logout callbacks that navigate directly from each screen.

**Why.** Authentication gating lives in one place. After process death, Navigation restores the back stack but the in-memory session is gone; following the session sends the user back to login instead of showing wallet screens without a session.

---

## 22. ViewModels expose formatted UI models, through one shared mapping

**Decision.** ViewModels turn domain models into small UI models (`AccountUiModel`, `TransactionUiModel`, `StatementUiModel`) with strings already formatted by the shared `MoneyFormatter` and `DateFormatter`. One `Outcome.toUiState(isEmpty, errorMessageRes, transform)` extension converts every use-case result into `UiState`.

**Why.** Composables only render text; formatting and state mapping exist once and are covered by the ViewModel tests with a fixed locale and clock.
