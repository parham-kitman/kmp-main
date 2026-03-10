# KMP Architecture

Use this file as the single architecture source of truth for this skill.

## Table of Contents

1. Module Topology
2. Ownership Contract
3. Canonical Dependency Direction
4. Layer Contracts
5. Feature Module Folder Shape
6. Interface and Implementation Contract
7. State and Concurrency Contract
8. Interop Boundary (SKIE)
9. Multi-App Composition
10. Testing and Delivery Gates
11. Review Checklist (PR Gate)
12. Migration Guidance
13. Upgrade and Failure Playbook

## Module Topology

Prefer explicit dependency direction:

- `commonMain` shared modules:
  - `:shared:core` for infrastructure and cross-cutting services.
  - `:shared:performance` for performance domain.
  - `:shared:wellness` for wellness domain.
  - `:shared:admin` for admin domain.
- Native app layers:
  - Android: platform ViewModels + Compose UI.
  - iOS: platform ViewModels + SwiftUI UI.

Rule: platform modules may depend on shared modules; shared modules must not depend on platform frameworks.

Reference project structure:

```text
kmp/
├── composeApp/
│   └── src/
│       ├── androidMain/
│       └── androidUnitTest/
├── iosApp/
│   ├── iosApp/
│   └── iosApp.xcodeproj/
├── shared/
│   ├── core/
│   │   └── src/{commonMain,commonTest,androidMain,iosMain}
│   ├── performance/
│   │   └── src/commonMain/{domain,data,di}
│   ├── wellness/ (same shape)
│   └── admin/ (same shape)
└── build files
```

## Ownership Contract

Shared (`commonMain`) owns:

- Networking stack (Ktor client, interceptors, auth refresh, retry).
- Logging abstraction (Kermit calls from shared, crash sink wired natively).
- Error model (`AppError` sealed hierarchy) and `Result<T>` wrappers.
- Serialization models and DTOs (`kotlinx.serialization`).
- Date/time handling (`kotlinx-datetime`; avoid platform date APIs in shared).
- Auth/session rules (refresh, auth state, logout behavior).
- Repository interfaces and implementations.
- UseCases as the platform contract boundary.
- SQLDelight local storage and reactive `Flow` queries.
- Shared Koin modules for all shared concerns.

`expect/actual` is allowed for platform-backed contracts such as:

- Token storage (Keychain vs EncryptedSharedPreferences).
- Background scheduling (BGTaskScheduler vs WorkManager).
- Dispatcher provisioning (main/io/default binding).

Platform-native only (never shared):

- Platform ViewModel implementations and UI state holders.
- Optional native wrapper services that adapt shared UseCases to platform-friendly APIs.
- Crash SDK initialization (Firebase/Sentry/etc.).
- Push notification registration.
- Deep-link routing.
- Analytics SDK calls.
- DI root assembly at app startup.

Wrapper rule:

- Native wrappers may adapt shared contracts for platform ergonomics.
- Native wrappers must not own cross-platform business rules, repository logic, or network/data-source access.

ViewModels are platform-owned and should consume shared UseCases directly or through thin native wrappers.

## Canonical Dependency Direction

Enforce this call chain:

- `ViewModel -> UseCase -> Repository Interface -> Repository Implementation -> Ktor/SQLDelight`.

Boundary rule:

- ViewModels never call repositories, HTTP clients, or databases directly.

DI rule:

- Shared modules define and export their own Koin modules.
- Each app assembles shared modules with platform modules at startup.
- Platform composition can vary per app without changing shared infrastructure.

## Layer Contracts

### Core Layer (`:shared:core`)

- Responsibility:
  - Networking bootstrap, logging abstractions, error primitives, time/locale/serialization helpers, dispatcher abstractions, shared DI primitives.
- Must not:
  - Contain feature business rules.
  - Contain UI/navigation/state presentation concerns.
  - Import platform UI frameworks.

### Domain Layer (inside feature modules)

- Responsibility:
  - Business entities/value objects, repository interfaces, use-cases.
- Must not:
  - Depend on transport/DTO/SQL/platform APIs.

### Data Layer (inside feature modules)

- Responsibility:
  - Implement repository contracts, coordinate remote/local sources, perform mapping and error normalization.
- Allowed:
  - Ktor/SQLDelight/platform adapters via `expect/actual` or injected interfaces.
- Must not:
  - Decide UI presentation or navigation behavior.

### UseCase Layer

- Responsibility:
  - Represent user intents and business transactions.
  - Expose stable contracts to platform ViewModels.
- Contract:
  - Inputs are command/query objects or simple params.
  - Outputs are domain models and typed outcomes/errors.
  - Do not expose repository/transport-specific types.

## Feature Module Folder Shape

Recommended shape inside each feature module (`performance`, `wellness`, `admin`):

- `domain/model`
- `domain/repository`
- `domain/usecase`
- `data/remote`
- `data/local`
- `data/repository`
- `data/mapper`
- `di`

## Interface and Implementation Contract

1. Domain declares repository interface and use-case contract.
2. Data provides repository implementation.
3. DI binds implementation to interface.
4. Platform ViewModel injects and calls UseCase only.

## State and Concurrency Contract

- Model screen state as immutable `UiState` in shared code.
- Expose `StateFlow<UiState>` for persistent state and explicit one-off events for transient actions.
- Inject dispatchers (`main`, `io`, `default`) through an abstraction for testability.
- Use structured concurrency and cancel child work on screen teardown.
- Avoid global coroutines and hidden shared mutable state.

## Interop Boundary (SKIE)

- Treat SKIE as the default boundary between shared Kotlin and Swift code.
- Keep domain contracts Kotlin-first; let SKIE generate Swift-friendly wrappers instead of hand-written bridge layers.
- Prefer exposing stable `suspend` and `Flow` APIs from shared feature facades, then consume SKIE output in SwiftUI.
- Keep SKIE configuration in build logic and document any non-default feature flags per module.
- Use targeted per-group overrides only when required by platform constraints.

## Multi-App Composition

- Keep `core` reusable and stable across apps.
- Compose each app from `core + selected feature modules`.
- Share infrastructure across apps; allow domain models/API contracts/business rules to diverge by feature module when product needs differ.

Example composition:

- Coach app: `core + performance`.
- Athlete app: `core + wellness`.

## Testing and Delivery Gates

- Shared modules compile without Android/iOS UI imports.
- Shared modules use `core + feature domains` boundaries consistently.
- Platform ViewModels depend only on UseCases.
- Feature has deterministic loading, success, empty, and error states.
- Both platforms consume the same shared state contract.
- New shared logic has unit tests and failure-path coverage.
- Logging and analytics events are consistent across platforms.

## Schema Evolution Rule (SQLDelight)

- Keep database file names stable across normal releases; do not use filename version bumps as migration strategy.
- Encode every shared schema change with ordered SQLDelight migration files (`1.sqm`, `2.sqm`, ...).
- Prefer additive and idempotent migrations first, then data backfill, then optional cleanup in a later release.
- Validate migrations against real upgrade paths (existing app data) during CI/release gates.

For complete test pyramid and CI sequencing, use `testing-architecture-readme.md`.

## Review Checklist (PR Gate)

1. Does each platform ViewModel call UseCases only?
2. Are repository interfaces in domain and implementations in data?
3. Do DTO/transport types stay out of domain/use-case outputs?
4. Are errors normalized before crossing use-case boundaries?
5. Does `core` remain feature-agnostic?
6. Are tests added at the lowest valid layer?

## Migration Guidance

If architecture is currently mixed:

1. Extract repository interfaces into `domain/repository`.
2. Move orchestration into `domain/usecase`.
3. Move network/DB specifics into `data/*`.
4. Add mapper and typed error boundaries in data.
5. Rewire DI and simplify platform ViewModels to UseCase-only dependencies.

## Upgrade and Failure Playbook

Keep a maintained matrix of tested toolchain combinations:

- Kotlin + Kotlin Gradle Plugin
- SKIE plugin
- Ktor client
- SQLDelight plugin/runtime/driver
- Koin runtime/annotations/compiler (if used)
- Android Gradle Plugin + Gradle
- Xcode + iOS SDK

Rules:

- Pin known-good versions in source control.
- Upgrade one axis at a time (for example Kotlin first, then SKIE).
- Run Android + iOS compile/test gates for each matrix change.

Common failure modes:

1. Toolchain drift breaks builds.
   - Symptom: Gradle sync/link failures after upgrades.
   - Response: revert to matrix baseline, then re-upgrade in smaller steps.
2. Boundary erosion in platform layers.
   - Symptom: ViewModel imports repositories or clients directly.
   - Response: restore `ViewModel -> UseCase` contract and add architectural lint/checks.
3. Cross-platform behavior drift.
   - Symptom: auth retry, timeout, or error semantics differ across platforms.
   - Response: add parity tests around shared network and error mapping behavior.
4. Shared API bloat over time.
   - Symptom: broad, unstable UseCase APIs and brittle callers.
   - Response: split contracts by feature intent and tighten ownership boundaries.
