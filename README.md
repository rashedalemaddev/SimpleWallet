# Simple Wallet

## 1. Overview

Simple Wallet is a small Android app built with Kotlin and Jetpack Compose. A user signs in, sees wallet accounts in several currencies (USD, EUR, SGD) and opens any account to see its transactions from the last 30 days, newest first. Each transaction shows its date and time, description, type, signed amount and the balance after it.

The feature set is deliberately small. The focus is a clear, testable structure: UI, business rules and data access are separated, so the mock services can be replaced by a real backend without changing the UI or the business logic.

## 2. Requirements

| | |
|---|---|
| Platform | Android 11 (API 30) or newer, phone or emulator |
| Language | Kotlin 2.5.0 |
| Build | Gradle 9.9.4 (wrapper included, checksum-verified), Android Gradle Plugin 9.5.3 |
| JDK | 17 or newer (the JDK bundled with Android Studio works) |
| Android SDK | compileSdk 37.2, targetSdk 37, minSdk 30 |
| IDE (optional) | An Android Studio release that supports AGP 9.5 |

No API keys, accounts or extra configuration are needed. If the SDK platform or build tools are missing and the SDK licences are accepted, Gradle downloads them on the first build.

## 3. How to Run

Clone the repository:

```bash
git clone <repository-url>
cd <repository-folder>
```

Gradle needs to know where the Android SDK is. Either set `ANDROID_HOME`, or create `local.properties` with `sdk.dir=/path/to/Android/sdk` (Android Studio does this automatically; the file is not committed on purpose).

macOS / Linux:

```bash
./gradlew assembleDebug          # build the debug APK
./gradlew testDebugUnitTest      # run the unit tests
./gradlew lint                   # run Android Lint
./gradlew installDebug           # install on a running emulator or connected device
```

Windows (PowerShell):

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat lint
.\gradlew.bat installDebug
```

Or open the project in Android Studio and press **Run**.

Reports: `app/build/reports/tests/testDebugUnitTest/index.html` and `app/build/reports/lint-results-debug.html`.

## 4. Test Credentials

| Email | Password |
|---|---|
| `demo@example.com` | `password123` |

These are test credentials for the mock authentication service only (`MockAuthRemoteDataSource`). They are not real credentials and do not protect anything.

## 5. Architecture

### Approach

Feature-based Clean Architecture in a single Gradle module. Each feature (`auth`, `wallet`) has three layers, and a small `core` package holds what all features share.

- **Presentation**: Compose screens, ViewModels and one immutable state object per screen.
- **Domain**: plain Kotlin models, repository interfaces and use cases. It holds the business rules and has no Android imports.
- **Data**: repository implementations, remote data sources (mocked), DTOs and mappers.

Dependencies point towards the domain: `presentation → domain ← data`.

### Packages

```
com.uaeaa.rashedalemadsimplewallet
├── app/            WalletApplication, AppContainer (manual DI), MainActivity, navigation, theme
├── core/
│   ├── model/      Money (BigDecimal + Currency)
│   ├── result/     Outcome<T, E> and outcomeOf (exception → typed error)
│   ├── format/     MoneyFormatter, DateFormatter
│   └── ui/         UiState, StateContent, Outcome → UiState mapping
└── feature/
    ├── auth/
    │   ├── domain/        Credentials, User, LoginError, AuthRepository, SessionRepository,
    │   │                  CredentialsValidator, LoginUseCase, LogoutUseCase
    │   ├── data/          AuthRemoteDataSource + MockAuthRemoteDataSource,
    │   │                  DefaultAuthRepository, InMemorySessionRepository
    │   └── presentation/  LoginRoute/LoginScreen, LoginViewModel, LoginUiState
    └── wallet/
        ├── domain/        Account, Transaction, TransactionType, AccountStatement, WalletError,
        │                  WalletRepository, GetAccountsUseCase, GetAccountStatementUseCase
        ├── data/          remote/ (WalletRemoteDataSource + MockWalletRemoteDataSource, dto/),
        │                  mapper/, DefaultWalletRepository
        └── presentation/  dashboard/, statement/, model/ (UI models), component/
```

### Data flow

```
 ┌──────────────┐  user event   ┌───────────────┐  call   ┌──────────────┐  call   ┌──────────────────┐  call   ┌─────────────────────┐
 │ Compose      │ ────────────▶ │ ViewModel     │ ──────▶ │ Use case     │ ──────▶ │ Repository       │ ──────▶ │ Remote data source  │
 │ Route/Screen │               │               │         │ (domain)     │         │ (interface in    │         │ (mock today)        │
 │              │ ◀──────────── │ StateFlow of  │ ◀────── │              │ ◀────── │  domain, impl in │ ◀────── │                     │
 └──────────────┘  UiState      │ UiState       │ Outcome └──────────────┘ Outcome │  data)           │  DTOs   └─────────────────────┘
                                └───────────────┘                                  └──────────────────┘
                                                                                   DTO → domain mapping,
                                                                                   exception → typed error
```

State flows one way. A screen only renders its state and sends events; it never reads data directly. Screens are split into a stateful `XxxRoute` (gets the ViewModel and collects state with `collectAsStateWithLifecycle`) and a stateless `XxxScreen` that is previewed in each state.

Statement example: `StatementViewModel` reads `accountId` from `SavedStateHandle` → `GetAccountStatementUseCase` loads the account, works out the window start from the injected `Clock` and calls `WalletRepository.getTransactions(accountId, from)` → `DefaultWalletRepository` calls the data source and maps DTOs to domain models → the use case sorts newest first → the ViewModel maps the `Outcome` to `Loading / Success / Empty / Error`.

### Important design decisions

| Decision | Why |
|---|---|
| Money is `BigDecimal` + `java.util.Currency`, never `Double` | Floating point cannot represent most decimal amounts exactly. |
| The 30-day rule lives in `GetAccountStatementUseCase` | It is a business rule. The use case computes `from` (start of the day 30 days ago, in the clock's time zone) and sorts newest first. |
| `WalletRepository.getTransactions(accountId, from: Instant)` | A real backend can filter on the server, and pagination can be added later without changing callers. |
| `java.time.Clock` is injected | Date logic is tested with a fixed clock. Part of the JDK, so no library is needed. |
| Mock data is generated relative to the clock | Fixed dates would leave the statement empty a month later. Some transactions are older than 30 days on purpose, and each `balanceAfter` agrees with the amounts. The SGD account only has old transactions, to show the empty state. |
| Only a mock **remote** data source | No empty local or cache layers. A real API or a cache can be added behind the same repository. |
| Typed errors: sealed `LoginError` and `WalletError` inside `Outcome` | Every case is handled in a `when`; the UI maps errors to string resources with extension functions. `outcomeOf` converts exceptions at the data boundary and never swallows coroutine cancellation. |
| One `UiState` type, one `StateContent` composable and one `Outcome → UiState` mapping | Loading, Empty, Error (with Retry) and Success look and behave the same on every list screen, with no copy-paste. The login form keeps its own small form state, because it is a form, not a loaded list. |
| ViewModels expose formatted UI models | Composables stay simple; `MoneyFormatter` and `DateFormatter` are shared by every account and screen. |
| `TransactionType` enum with an `isCredit` flag | A new transaction type is one enum value plus one label. |
| Navigation follows the session | `WalletNavHost` observes the in-memory session: signing in opens the dashboard; signing out, or a back stack restored after process death without a session, returns to login with the back stack cleared. |
| Manual DI (`AppContainer`) + `viewModelFactory { initializer { } }` | Three screens do not need a DI framework; all wiring is visible in one file. |
| Mock data sources run on an injected `CoroutineDispatcher` with a short `delay` | Loading states are real, and tests control time. |

### How the structure supports future changes

| Change | Where it goes |
|---|---|
| More currencies | Data only; add a symbol entry in `MoneyFormatter` if the platform symbol is not wanted |
| More account types | A field or enum on `Account`; formatting and state handling are unchanged |
| Real backend | A new `WalletRemoteDataSource` / `AuthRemoteDataSource` implementation, swapped in `AppContainer` |
| Pagination | The repository already takes a start instant; add a page key or cursor |
| More authentication methods | New `AuthRepository` methods or data sources; session and navigation are unchanged |
| More transaction types | One `TransactionType` value and one string resource |

### Tests

Unit tests (JUnit 4 + kotlinx-coroutines-test, hand-written fakes, fixed `Clock` in a non-UTC zone):

| Area | Covered |
|---|---|
| `CredentialsValidator` | Empty email, blank email, empty password, invalid email formats, valid input |
| `Credentials` | `toString()` does not reveal the password |
| `LoginUseCase` | Success starts a session, invalid credentials, validation short-circuits, email trimming |
| `DefaultAuthRepository` | Accepted, rejected and failing service map to the right result |
| `GetAccountsUseCase` | Returns accounts, propagates errors |
| `GetAccountStatementUseCase` | Exact `from` value (day-30 boundary in the clock's zone), boundary included, older excluded, newest first, empty statement, unknown account |
| `MockWalletRemoteDataSource` | Applies `from` correctly, keeps older data outside the window, consistent balances, unknown account |
| `MoneyFormatter` | USD `$`, EUR `€`, SGD `S$`, signed amounts |
| `LoginViewModel`, `DashboardViewModel`, `StatementViewModel` | Loading → Success / Empty / Error, retry, editing clears errors, password field cleared after login, logout |

## 6. Dependencies

All are official Jetpack or Kotlin libraries, managed in `gradle/libs.versions.toml`.

| Dependency | Version | Why |
|---|---|---|
| Compose BOM, `ui`, `material3` | BOM 2026.12.00 | The UI toolkit; the BOM keeps Compose artifacts aligned. |
| `ui-tooling-preview` / `ui-tooling` (debug only) | from BOM | `@Preview` for each screen state. |
| `activity-compose` | 1.13.0 | Hosts Compose in `MainActivity`. |
| `lifecycle-viewmodel-compose` | 2.11.1 | ViewModels and the official `viewModelFactory` used for manual DI. |
| `lifecycle-runtime-compose` | 2.11.1 | `collectAsStateWithLifecycle`, so collection stops when the UI is not visible. |
| `navigation-compose` | 2.10.2 | Navigation between the three screens and back stack handling. |
| `kotlinx-coroutines-android` | 1.11.0 | Coroutines, `StateFlow` and `Dispatchers.Main`. |
| `junit` (test) | 4.13.2 | Unit test framework. |
| `kotlinx-coroutines-test` (test) | 1.11.0 | Virtual time and test dispatchers for coroutine code. |

Left out on purpose: Retrofit, Room, Hilt, JSON/serialization libraries, mocking libraries, Turbine and Accompanist. None is needed at this scope; see Trade-offs.

## 7. Security

### Measures in the app

- No `INTERNET` permission: the app does not use the network.
- `android:allowBackup="false"`, plus backup and data-extraction rules that exclude every domain, so no Android version backs up or transfers app data.
- Only the launcher activity is exported.
- `FLAG_SECURE` while the dashboard or a statement is showing: no screenshots or screen recording, and balances are hidden in the recent-apps view.
- The password field is Material 3's `OutlinedSecureTextField` backed by a `TextFieldState`. It always obscures the text (`TextObfuscationMode.Hidden`, so not even the last typed character is shown briefly), blocks copy and cut, and uses `KeyboardType.Password` with autocorrect off, so keyboards do not learn or suggest it.
- The password is not part of the immutable `LoginUiState`. It lives only in the ViewModel's `TextFieldState`, which is deliberately not saved to `SavedStateHandle` (and `rememberTextFieldState` is not used), so it never ends up in the saved instance state. It is cleared after a successful login, is never stored or logged, and `Credentials.toString()` masks it.
- The session is kept in memory only. Logout clears it and the back stack.
- No `Log` calls in production code.
- R8 minification and resource shrinking for release builds.
- The Gradle wrapper distribution is pinned with a SHA-256 checksum.
- `.gitignore` keeps `local.properties`, build output, IDE files and keystores out of the repository.

### Checks performed

| Check | Scope | Result |
|---|---|---|
| Android Lint (`lint`, `lintRelease`) | Debug and release variants | 0 issues |
| Kotlin compiler warnings | Main and test sources | 0 warnings |
| Merged release manifest review | Permissions and exported components | No `INTERNET` permission, see notes below |
| Manual review (grep) | `Log`, `println`, `printStackTrace`, credentials | None in production code; demo credentials only in `MockAuthRemoteDataSource` |
| Semgrep | Kotlin and Android rules | _To be filled in: command and result_ |
| MobSF (static) | Release APK | _To be filled in: score and findings_ |

### Known items

- AndroidX adds two entries to the merged manifest: `ProfileInstallReceiver` is exported but protected by `android.permission.DUMP` (only the system and adb shell hold it), and `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION` is a signature-level permission. Both are standard and not exploitable by other apps.
- The documented demo credentials are in the mock data source by design.
- Unit tests contain dummy passwords as test data.

## 8. Trade-offs

### Decisions agreed during design

1. **Who applies the 30-day filter.** The use case owns the rule: it computes `from` and sorts newest first. The repository contract is "transactions at or after `from`", so a real backend can filter on the server; the mock data source applies `from` the way a server applies a query parameter. The use case does not filter a second time, which would duplicate the rule. Tests cover both sides: the fake repository records every `from` it receives, so the use-case tests assert the exact boundary in the clock's zone and the ordering, and `MockWalletRemoteDataSourceTest` checks that the data source applies `from` correctly.
2. **Currency symbols.** `NumberFormat` handles grouping, decimals and symbol placement for the device locale, but the currency symbol is fixed for supported currencies (`$`, `€`, `S$`). The platform symbol depends on both the locale and the runtime: with English locales SGD is shown as `SGD` or `$`, and the JVM used for unit tests ships different locale data than Android. The small map in `MoneyFormatter` makes the output match the brief and the tests on any device; other currencies fall back to `Currency.getSymbol(locale)`.

### Kept simple on purpose

- Authentication and wallet data are mocked behind interfaces; there is no real backend.
- The session lives in memory, so killing the app signs the user out.
- One Gradle module; feature packages keep the boundaries clear without the cost of extra modules.
- The empty statement state shows a message without the account header, so every list screen uses the same shared state handling.
- A transaction with an unknown type makes the statement load fail with a generic error instead of being skipped.
- The password `TextFieldState` is held by `LoginViewModel` instead of being a plain string in `LoginUiState`. This is the state holder the secure field requires, and it keeps the password out of copied state objects and saved state.
- Plain Material 3 UI without animations.

### What I would improve for production

- A real API with token-based authentication and refresh, behind the existing data source interfaces.
- Encrypted token storage with the Android Keystore, and certificate pinning.
- An offline cache with the repository as the single source of truth.
- Paging for long statements.
- Biometric re-authentication and session timeout.
- Multi-module features, CI running lint and tests, UI and screenshot tests.

### Considered but not done

| Option | Why not now |
|---|---|
| Hilt | Manual DI in one `AppContainer` is enough for three screens and is easier to follow. |
| Room cache | No real backend to cache; an empty local layer would add code without value. |
| Retrofit | No network is used; the data source interface is where it would plug in. |
| Encrypted storage | Nothing sensitive is persisted: the session is in memory only. |
| Certificate pinning | No network traffic to protect. |
| Biometrics | Out of scope for a mocked login; would sit in front of the session. |
| Pagination | 30 days of mock data is small; the `from` parameter leaves room for a cursor later. |
| Mock data from a JSON asset | Fixed dates go stale; it would also need a JSON library or a hand-written parser. |
