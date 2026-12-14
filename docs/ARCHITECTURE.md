# Architecture

This page goes into more detail than the Architecture section of the [README](../README.md). The reasons behind each decision, and the alternatives considered, are in [DECISIONS.md](DECISIONS.md).

## Principles applied

| Principle | How it shows up here |
|---|---|
| Dependency rule | Every dependency points inwards to the domain. The domain has no Android, Compose or data imports. |
| Dependency inversion | Repository interfaces are declared in the domain and implemented in the data layer, so data depends on domain and not the other way round. |
| Single responsibility | Screens render, ViewModels hold screen state, use cases own the business rules (validation, the 30-day window, ordering), and repositories and data sources fetch data. |
| Separation of concerns | No business logic in composables, no networking or storage in the UI, no Android types in the domain. |
| Composition root | `AppContainer` is the only place that creates the concrete repositories and data sources and wires them together. |
| Open/closed | A real backend is a new data source swapped in `AppContainer`. Domain and UI stay untouched. |

In short: the domain is the stable core. Presentation depends on it, data implements its interfaces, and only `AppContainer` knows the concrete classes, so any outer layer can be replaced without touching the business rules.

## Packages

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

## Data flow in text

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

Statement example: `StatementViewModel` reads `accountId` from `SavedStateHandle` → `GetAccountStatementUseCase` loads the account, works out the window start from the injected `Clock` and calls `WalletRepository.getTransactions(accountId, from)` → `DefaultWalletRepository` calls the data source and maps DTOs to domain models → the use case sorts newest first → the ViewModel maps the `Outcome` to `Loading / Success / Empty / Error`.

## Login sequence

Navigation is not triggered by the login screen: `WalletNavHost` follows the session.

```mermaid
sequenceDiagram
    actor User
    participant LS as LoginScreen
    participant LVM as LoginViewModel
    participant LUC as LoginUseCase
    participant CV as CredentialsValidator
    participant AR as AuthRepository
    participant SR as SessionRepository
    participant NH as WalletNavHost

    User->>LS: enter email and password, tap Log in
    LS->>LVM: onLoginClick()
    LVM->>LVM: isLoading = true
    LVM->>LUC: invoke(Credentials(email, password))
    LUC->>LUC: trim email
    LUC->>CV: validate(credentials)
    alt empty or invalid input
        CV-->>LUC: LoginError
        LUC-->>LVM: Failure(LoginError)
        LVM-->>LS: field highlighted, error message
    else valid input
        LUC->>AR: login(credentials)
        alt wrong credentials or service failure
            AR-->>LUC: Failure(InvalidCredentials or Unexpected)
            LUC-->>LVM: Failure
            LVM-->>LS: error message
        else success
            AR-->>LUC: Success(User)
            LUC->>SR: start(user)
            LUC-->>LVM: Success(User)
            LVM->>LVM: clear password field, isLoading = false
            SR-->>NH: currentUser is not null
            NH->>NH: navigate to dashboard, login removed from back stack
        end
    end
```

Logout works the same way in reverse: `LogoutUseCase` clears the session, and `WalletNavHost` returns to login with the back stack cleared.

## Account statement sequence

```mermaid
sequenceDiagram
    participant SVM as StatementViewModel
    participant UC as GetAccountStatementUseCase
    participant C as Clock
    participant WR as WalletRepository
    participant DS as WalletRemoteDataSource

    SVM->>UC: invoke(accountId)
    UC->>WR: getAccount(accountId)
    WR->>DS: getAccount(accountId)
    DS-->>WR: AccountDto
    WR-->>UC: Success(Account)
    UC->>C: LocalDate.now(clock)
    UC->>UC: from = start of the day 30 days ago, in the clock's zone
    UC->>WR: getTransactions(accountId, from)
    WR->>DS: getTransactions(accountId, from.toEpochMilli())
    DS-->>WR: TransactionDtos at or after from
    WR-->>UC: Success(transactions), mapped to domain
    UC->>UC: sort newest first
    UC-->>SVM: Success(AccountStatement)
    SVM->>SVM: Success(StatementUiModel), or Empty if there are no transactions
```

## Design decisions at a glance

| Decision | Why |
|---|---|
| Money is `BigDecimal` + `java.util.Currency`, never `Double` | Floating point cannot represent most decimal amounts exactly. |
| The 30-day rule lives in `GetAccountStatementUseCase` | It is a business rule. The use case computes `from` (start of the day 30 days ago, in the clock's time zone) and sorts newest first. |
| `WalletRepository.getTransactions(accountId, from: Instant)` | A real backend can filter on the server, and pagination can be added later without changing callers. |
| `java.time.Clock` is injected | Date logic is tested with a fixed clock. Part of the JDK, so no library is needed. |
| Mock data is generated relative to the clock | Fixed dates would leave the statement empty a month later. Some transactions are older than 30 days on purpose, and each `balanceAfter` agrees with the amounts. The SGD account only has old transactions, to show the empty state. |
| Only a mock **remote** data source | No empty local or cache layers. A real API or a cache can be added behind the same repository. |
| Typed errors: sealed `LoginError` and `WalletError` inside `Outcome` | Every case is handled in a `when`; the UI maps errors to string resources with extension functions. `outcomeOf` converts exceptions at the data boundary and never swallows coroutine cancellation. |
| One `UiState` type, one `StateContent` composable and one `Outcome → UiState` mapping | Loading, Empty, Error (with Retry) and Success look and behave the same on every list screen. The login form keeps its own small form state. |
| ViewModels expose formatted UI models | Composables stay simple; `MoneyFormatter` and `DateFormatter` are shared by every account and screen. |
| `TransactionType` enum with an `isCredit` flag | A new transaction type is one enum value plus one label. |
| Navigation follows the session | `WalletNavHost` observes the in-memory session: signing in opens the dashboard; signing out, or a back stack restored after process death without a session, returns to login with the back stack cleared. |
| Manual DI (`AppContainer`) + `viewModelFactory { initializer { } }` | Three screens do not need a DI framework; all wiring is visible in one file. |
| Mock data sources run on an injected `CoroutineDispatcher` with a short `delay` | Loading states are real, and tests control time. |

## How the structure supports future changes

| Change | Where it goes |
|---|---|
| More currencies | Data only; add a symbol entry in `MoneyFormatter` if the platform symbol is not wanted |
| More account types | A field or enum on `Account`; formatting and state handling are unchanged |
| Real backend | A new `WalletRemoteDataSource` / `AuthRemoteDataSource` implementation, swapped in `AppContainer` |
| Pagination | The repository already takes a start instant; add a page key or cursor |
| More authentication methods | New `AuthRepository` methods or data sources; session and navigation are unchanged |
| More transaction types | One `TransactionType` value and one string resource |

## Tests in detail

Unit tests use JUnit 4, kotlinx-coroutines-test, hand-written fakes and a fixed `Clock` in a non-UTC zone (Asia/Dubai, at a moment when the local date and the UTC date differ).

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
