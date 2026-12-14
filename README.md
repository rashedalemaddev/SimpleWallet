# Simple Wallet

![Kotlin](https://img.shields.io/badge/Kotlin-2.4.21-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![minSdk](https://img.shields.io/badge/minSdk-30-3DDC84?logo=android&logoColor=white)
![Unit tests](https://img.shields.io/badge/unit%20tests-43%20passing-brightgreen)

**Contents:** [1. Overview](#1-overview) · [2. Requirements](#2-requirements) · [3. How to Run](#3-how-to-run) · [4. Test Credentials](#4-test-credentials) · [5. Architecture](#5-architecture) · [6. Dependencies](#6-dependencies) · [7. Security](#7-security) · [8. Trade-offs](#8-trade-offs)

## 1. Overview

Simple Wallet is a small Android app built with Kotlin and Jetpack Compose. A user signs in, sees wallet accounts in USD, EUR and SGD, and opens any account to see its transactions from the last 30 days, newest first. Each transaction shows its date and time, description, type, signed amount and the balance after it.

The feature set is deliberately small. The focus is a clear, testable structure: UI, business rules and data access are separated, so the mock services can be replaced by a real backend without changing the UI or the business logic.

The structure at a glance: see the [class-level architecture diagram](#class-level-dependencies).

More detail: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md), [docs/DECISIONS.md](docs/DECISIONS.md) and [docs/SECURITY.md](docs/SECURITY.md).

## 2. Requirements

| Item | Requirement |
|---|---|
| Platform | Android 11 (API 30) or newer, phone or emulator |
| Language | Kotlin 2.4.21 (with the matching Compose compiler plugin) |
| Build | Gradle 9.9.4 (wrapper included, checksum-verified), Android Gradle Plugin 9.5.3 |
| JDK | 17 or newer (Android Studio's bundled JDK works) |
| Android SDK | compileSdk 37.2, targetSdk 37, minSdk 30 |
| IDE (optional) | Android Studio Rabbit 2 (2026.2.2) or newer; current stable is Rabbit 3 (2026.2.3) |

These are the newest versions the current stable Android Studio supports. Kotlin 2.5.0 is not yet listed as supported by Android Studio and AGP, so the project stays on 2.4.x. No API keys or extra configuration are needed. Missing SDK packages are downloaded on the first build if the SDK licences are accepted.

## 3. How to Run

```bash
git clone https://github.com/rashedalemaddev/SimpleWallet.git
cd SimpleWallet
```

**Android Studio:** open the project in Android Studio **Rabbit 2 (2026.2.2) or newer** (older versions cannot load AGP 9.5) and press **Run**.

**Command line (no Android Studio needed):** set `ANDROID_HOME` to your Android SDK, or create `local.properties` with `sdk.dir=/path/to/Android/sdk` (not committed on purpose). Then:

```bash
# macOS / Linux
./gradlew assembleDebug testDebugUnitTest lint
./gradlew installDebug
adb shell am start -n com.uaeaa.rashedalemadsimplewallet/.app.MainActivity
```

```powershell
# Windows (PowerShell)
.\gradlew.bat assembleDebug testDebugUnitTest lint
.\gradlew.bat installDebug
adb shell am start -n com.uaeaa.rashedalemadsimplewallet/.app.MainActivity
```

`installDebug` needs a running emulator or a device with USB debugging on. Reports are written to `app/build/reports/`.

## 4. Test Credentials

| Email | Password |
|---|---|
| `demo@example.com` | `password123` |

Test credentials for the mock authentication service only (`MockAuthRemoteDataSource`). They are not real and protect nothing.

## 5. Architecture

Feature-based Clean Architecture in a single Gradle module. Each feature (`auth`, `wallet`) has three layers, and `core` holds what features share (`Money`, `Outcome`, formatters, `UiState` and `StateContent`).

- **Presentation**: stateful `XxxRoute` + stateless `XxxScreen` composables, ViewModels, one immutable state per screen.
- **Domain**: plain Kotlin models, repository interfaces and use cases. It holds the business rules and has no Android imports.
- **Data**: repository implementations, remote data sources (mocked), DTOs and mappers.

### Class-level dependencies

```mermaid
flowchart TB
    subgraph APP["app · composition root"]
        MA[MainActivity] --> NAV[WalletNavHost]
        AC[AppContainer]
    end

    subgraph PRES["presentation"]
        LR[LoginRoute] --> LVM[LoginViewModel]
        DR[DashboardRoute] --> DVM[DashboardViewModel]
        STR[StatementRoute] --> SVM[StatementViewModel]
    end

    subgraph DOM["domain · pure Kotlin"]
        LUC[LoginUseCase] --> CV[CredentialsValidator]
        LOUC[LogoutUseCase]
        GAU[GetAccountsUseCase]
        GSU[GetAccountStatementUseCase]
        AR{{AuthRepository}}
        SR{{SessionRepository}}
        WR{{WalletRepository}}
    end

    subgraph DATA["data"]
        DAR[DefaultAuthRepository] -- AuthRemoteDataSource --> MAR[MockAuthRemoteDataSource]
        ISR[InMemorySessionRepository]
        DWR[DefaultWalletRepository] -- WalletRemoteDataSource --> MWR[MockWalletRemoteDataSource]
    end

    NAV --> LR & DR & STR
    LVM --> LUC
    DVM --> GAU & LOUC
    SVM --> GSU
    LUC --> AR & SR
    LOUC --> SR
    GAU --> WR
    GSU --> WR
    DAR -. implements .-> AR
    ISR -. implements .-> SR
    DWR -. implements .-> WR
    AC -. wires .-> DATA
```

Hexagons are domain interfaces; dotted arrows show the data layer implementing them, so every dependency points to the domain. Only AppContainer knows the concrete classes.

### Data flow

```mermaid
flowchart TB
    S[Screen] -- user event --> V[ViewModel]
    V -- calls --> U[Use case]
    U -- calls --> R[Repository]
    R -- calls --> D[Remote data source]
    D -- DTO --> R
    R -- domain model via mapper --> U
    U -- Outcome Success or Failure --> V
    V -- UiState via StateFlow --> S
```

State flows one way: a screen renders its state and sends events, and never reads data directly.

### Design principles

- **Dependency inversion:** the domain declares `WalletRepository`, `AuthRepository` and `SessionRepository`; the data layer implements them; only `AppContainer` picks the implementation. Replacing a mock with a real backend is a one-line change per data source in `AppContainer`.
- **Single responsibility:** `CredentialsValidator` only validates input; `GetAccountStatementUseCase` only owns the 30-day rule and the ordering.
- **Open/closed:** a new `TransactionType` is one enum value plus its label; a new currency is data, with at most one symbol entry in `MoneyFormatter`. Statement and formatting logic stay unchanged.
- **Interface segregation:** small, focused interfaces: `AuthRepository` has one method, `SessionRepository` only holds the session, `WalletRepository` has three read methods.

Full table: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md#principles-applied).

### Key decisions

- **Money** is `BigDecimal` + `java.util.Currency`, never `Double`.
- **The 30-day rule** lives in `GetAccountStatementUseCase`. It computes `from` (start of the day 30 days ago, in the zone of an injected `Clock`) and sorts newest first. `WalletRepository.getTransactions(accountId, from)` lets a backend filter on the server and leaves room for pagination.
- **Mock data** is generated relative to the clock, so it never goes stale. It includes transactions older than 30 days, consistent balances, and an SGD account with only old transactions (empty state).
- **Typed errors**: sealed `LoginError` and `WalletError` inside `Outcome`, mapped to string resources in the UI. Exceptions become typed errors at the data boundary without swallowing cancellation.
- **Shared state handling**: one `UiState`, one `StateContent` (Loading, Empty, Error with Retry, Success) and one `Outcome → UiState` mapping.
- **Navigation follows the session**: signing in opens the dashboard; signing out (or a restored back stack without a session) returns to login with the back stack cleared.
- **Manual DI** in `AppContainer` with `viewModelFactory { initializer { } }`; only a mock remote data source, no empty cache layers.

Sequence diagrams, principles, package tree and how the structure supports future changes: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md). Every decision with its alternatives: [docs/DECISIONS.md](docs/DECISIONS.md).

### Tests

43 unit tests (JUnit 4, kotlinx-coroutines-test, hand-written fakes, a fixed `Clock` in a non-UTC zone) cover credential validation, login success and failure, account retrieval, the exact 30-day boundary and newest-first ordering, the mock data source applying `from`, money formatting for USD, EUR and SGD, and the Loading / Success / Empty / Error transitions and logout in all three ViewModels. Full list: [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md#tests-in-detail).

## 6. Dependencies

All are official Jetpack or Kotlin libraries, managed in `gradle/libs.versions.toml`.

| Dependency | Why |
|---|---|
| Compose BOM 2026.12.00, `ui`, `material3` | UI toolkit; the BOM keeps Compose artifacts aligned. |
| `ui-tooling-preview`, `ui-tooling` (debug) | `@Preview` for each screen state. |
| `activity-compose` 1.13.0 | Hosts Compose in `MainActivity`. |
| `lifecycle-viewmodel-compose` 2.11.1 | ViewModels and `viewModelFactory` for manual DI. |
| `lifecycle-runtime-compose` 2.11.1 | `collectAsStateWithLifecycle`. |
| `navigation-compose` 2.10.2 | Navigation and back stack handling. |
| `kotlinx-coroutines-android` 1.11.0 | Coroutines, `StateFlow`, `Dispatchers.Main`. |
| `junit` 4.13.2, `kotlinx-coroutines-test` 1.11.0 (test) | Unit tests with virtual time. |

Left out on purpose: Retrofit, Room, Hilt, JSON libraries, mocking libraries, Turbine and Accompanist.

## 7. Security

### Measures

- No `INTERNET` permission; only the launcher activity is exported.
- `allowBackup="false"` plus exclude-all backup and data-extraction rules.
- `FLAG_SECURE` on the dashboard and statement in all builds.
- The password field is `OutlinedSecureTextField`: hidden by default with a show/hide toggle, copy and cut blocked in both modes, `KeyboardType.Password` without autocorrect. Its `TextFieldState` lives only in the ViewModel, is never saved (not even in saved instance state), and is cleared after login. `Credentials.toString()` masks it.
- Session in memory only; logout clears it and the back stack.
- Logging: the app code has no `Log` calls, so credentials and balances are never logged. For production: strip logs from release builds with R8 (`-assumenosideeffects class android.util.Log`) and redact sensitive data in crash reporting.
- R8 minification and resource shrinking in release; checksum-verified Gradle wrapper.

### Checks performed

| Check | Result |
|---|---|
| Android Lint (debug and release) | 0 issues |
| Kotlin compiler warnings | 0 |
| Merged release manifest review | No `INTERNET` permission; only standard AndroidX entries besides the launcher |
| Semgrep 1.128.0 `--config auto` | 1 finding, accepted: `exported_activity` on the launcher `MainActivity`, which takes no input |
| Semgrep 1.128.0 local rules (`kotlin/`, `generic/secrets`, `generic/gradle`) | 0 findings |
| MobSF | Not run |

Details on each result: [docs/SECURITY.md](docs/SECURITY.md).

### Scope and limits of the static analysis

The clean Lint and Semgrep results mainly reflect the small attack surface: no network, storage, WebView, cryptography or secrets. Semgrep only partly parsed `WalletNavHost.kt`. A production release would add dynamic analysis (MobSF dynamic, Frida), a manual OWASP MASVS review and a penetration test.

### Authentication in production

The brief does not require production-grade authentication. With a real backend, the server would issue a short-lived access token kept in memory only and a refresh token encrypted with an Android Keystore key, all over TLS with certificate pinning. Logout would revoke both tokens on the server and wipe them on the device. `MockAuthRemoteDataSource` stands in for that server; replacing it (wired in `AppContainer`) changes no domain or UI code.

The OWASP Mobile Top 10 hardening plan is in [docs/SECURITY.md](docs/SECURITY.md).

## 8. Trade-offs

### Decisions agreed during design

1. **Who applies the 30-day filter.** The use case owns the rule and computes `from`; the repository contract is "transactions at or after `from`", which the mock applies like a server query parameter. The use case does not filter twice. The fake repository records every `from`, so tests assert the exact boundary, and `MockWalletRemoteDataSourceTest` checks the data source applies it.
2. **Currency symbols.** `NumberFormat` handles grouping, decimals and placement, but the symbol is fixed for supported currencies (`$`, `€`, `S$`), because platform symbols differ by locale and between the JVM (tests) and Android, e.g. SGD shows as `SGD` or `$`. Other currencies fall back to `Currency.getSymbol(locale)`.

### Kept simple on purpose

- Mocked authentication and data behind interfaces; no real backend.
- In-memory session, so killing the app signs the user out.
- One Gradle module with feature packages.
- The empty statement shows a message without the account header, to keep shared state handling.
- An unknown transaction type fails the statement load instead of being skipped.
- Plain Material 3 UI without animations.

### What I would improve for production

- A real API (Retrofit or Ktor) with token refresh, and paging.
- **Offline cache: a security decision, not only a technical one.** Storing financial data on the device is a risk (rooted or stolen devices, backups), so I would add a cache only if the product needs offline access. If so: Room encrypted with SQLCipher (key in the Android Keystore), only the minimum data (e.g. the latest statement), wiped on logout, excluded from backup, with a TTL. Otherwise, always fetch from the server.
- Hilt once the graph grows; multi-module features.
- CI running lint, tests and Semgrep; UI and screenshot tests.
- The security hardening in [docs/SECURITY.md](docs/SECURITY.md).

### Scaling the codebase and the team

Each feature (`auth`, `wallet`) keeps its presentation, domain and data in its own package, so a new feature is a new package; only `AppContainer` and `WalletNavHost` wire it in. Several developers can work on different features in parallel with few merge conflicts. The only cross-feature link is the dashboard calling `LogoutUseCase`. One Gradle module is kept on purpose at this size; the packages map one-to-one to future `:feature:*` and `:core` modules.

### Security: considered but out of scope

- **Root/tamper detection and RASP** (Frida and other hooking, debuggers, emulators, repackaging, unofficial-store installs; Android's counterpart to iOS jailbreak detection): nothing sensitive to protect here; adds complexity and usually a commercial SDK.
- **Play Integrity attestation:** needs a backend to verify the verdict.
- **SSL/certificate pinning:** no network.
- **Encrypted storage** (Keystore, encrypted database): nothing is persisted.
- **Full OWASP MASVS audit and penetration test:** right for production, out of proportion for a mock challenge.
- **Biometric re-authentication and session timeout:** need a real session or token to protect.

Production plans for each: [docs/SECURITY.md](docs/SECURITY.md).

### Considered but not done

| Option | Why not now |
|---|---|
| Hilt | Manual DI in one `AppContainer` is enough for three screens. |
| Room cache | No real backend to cache. |
| Retrofit | No network; the data source interface is where it plugs in. |
| Pagination | 30 days of mock data is small; `from` leaves room for a cursor. |
| JSON asset for mock data | Fixed dates go stale; needs a parser. |
| MockK, Turbine | Fakes and `StateFlow.value` checks are enough. |
