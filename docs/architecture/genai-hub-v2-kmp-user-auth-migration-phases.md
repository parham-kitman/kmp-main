# GenAI Hub v2 — User & Auth Migration Plan (v1 iOS → KMP)

This README defines how to migrate user and authentication flows from the existing native iOS app (`genai-hub`) into KMP-based architecture while preserving active user continuity.

## Primary Constraint

We do **not** require general backward compatibility for internal architecture.
We **do** require existing users to keep working without account loss.

That means these must remain stable across migration:

- Firebase project/environment used by production app.
- Firebase Auth identity semantics (same UID for same account).
- Firestore user document path and core contract (`users/{uid}`).

## Current v1 Baseline (Source of Truth)

Current implementation in `genai-hub`:

- Firebase app bootstrapping and SDK setup:
  - `genai-hub/All in One AI/App/All_in_One_AIApp.swift`
- Auth behavior (anonymous bootstrap + token access helpers):
  - `genai-hub/All in One AI/Data/Repositories/AuthService.swift`
- User profile and Firestore document lifecycle:
  - `genai-hub/All in One AI/Data/Repositories/UserService.swift`
- Current user entity shape:
  - `genai-hub/All in One AI/Domain/Entities/User.swift`

## Target Architecture for v2

Follow KMP boundaries already adopted in this repo:

- Native UI remains native:
  - iOS: SwiftUI
  - Android: Compose
- Shared module owns business logic and state contracts.
- Firebase SDK calls remain platform-native behind thin adapters.

Canonical call chain:

- `Platform ViewModel -> Shared UseCase -> Shared Repository Interface -> Platform Firebase Adapter`

## Ownership Split

### Shared (KMP `shared`)

- Domain user model for app business rules (Kotlin-first contract).
- Auth/session use-cases (bootstrap, session state, sign-out orchestration).
- User profile use-cases (load profile state, update profile fields).
- User business rules (coins/subscription gating and validation).
- Error normalization and `UiState` contracts.

### Platform (iOS now, Android later)

- Firebase SDK initialization and environment wiring.
- Auth provider execution details (anonymous sign-in, Apple linking when enabled).
- Firestore reads/writes/listeners and mapping to shared contracts.
- Push token, analytics, crash SDK integrations.

## Data Contract Guardrails

Until a deliberate migration is run, keep these stable:

- Collection/doc path: `users/{uid}`.
- Existing field names used by production user records:
  - `created_at`, `updated_at`, `last_seen_at`
  - `email`, `name`, `gender`, `state`, `is_active`
  - `coins_available`, `coins_spent`, `favourites`, `app_version`
  - optional operational fields like `fcm_tokens`, `subscription`

Numeric safety rule:

- Any counter that may exceed 32-bit range should be modeled as Kotlin `Long` in shared and mapped to Swift `Int64`.

## SQLDelight Schema Change Best Practices

- Keep one stable cache database name per environment; do not rotate file names for normal schema evolution.
- Add explicit SQLDelight migration files (`1.sqm`, `2.sqm`, ...) for every table/column/index change.
- Make migrations idempotent and safe on partially upgraded devices where possible (`IF NOT EXISTS` / additive changes first).
- Prefer additive rollout first (add new columns/tables), then run data backfill, and only later remove deprecated fields.
- Treat migration files as production artifacts: code review them, test them on real upgrade paths, and keep ordering immutable.
- Validate migrations with shared tests and iOS framework build gates before release.
- Keep rollback strategy documented (app fallback behavior if migration fails, plus recovery path).

## Phased Plan

## Phase 0 — Contract Freeze and Readiness

**Goal:** Lock user/auth invariants before moving code.

- Freeze current Firestore user schema and required fields.
- Document auth identity invariant: existing account maps to same Firebase UID.
- Define shared contracts (interfaces only, no behavior move yet):
  - `UserAuthGateway`
  - `UserProfileGateway`
  - `UserSessionUseCase`
  - `UserProfileUseCase`
- Add baseline test fixtures representing real v1 user documents.

**Exit criteria**

- Shared contracts compile on all targets.
- Contract doc approved for UID + `users/{uid}` continuity.

## Phase 1 — Shared Domain + UseCase Skeleton

**Goal:** Move business semantics to shared without switching runtime wiring.

- Create shared user domain models (Kotlin-first, platform-agnostic).
- Implement shared use-cases for:
  - ensure signed-in user exists (anonymous if needed)
  - observe profile state
  - update profile fields
  - update coin balances with shared validation rules
- Keep adapters as stubs for iOS and Android.

**Exit criteria**

- Shared unit tests cover success/failure for core user rules.
- No platform APIs imported from shared source sets.

## Phase 2 — iOS Firebase Adapter Integration

**Goal:** Wire existing iOS Firebase services to shared interfaces.

- Implement iOS adapter for `UserAuthGateway` using FirebaseAuth.
- Implement iOS adapter for `UserProfileGateway` using Firestore.
- Route SwiftUI ViewModels to shared use-cases via SKIE.
- Keep UI behavior unchanged (same user-visible flow).

**Exit criteria**

- Existing iOS users can open app and resolve same profile data.
- UID and `users/{uid}` continuity verified on test accounts.
- iOS build + shared framework link pass.

## Phase 3 — Cutover and Stabilization (iOS)

**Goal:** Complete iOS cutover from old service-centric flow to shared use-cases.

- Replace direct `UserService` rule logic with shared use-cases.
- Keep platform adapter adaptation-only (no duplicated business defaults).
- Add regression tests for:
  - anonymous bootstrap
  - profile load/update
  - coin update paths
  - sign-out state reset

**Exit criteria**

- iOS app uses shared use-cases for user/auth domain rules.
- No user migration incidents in canary cohort.

## Phase 4 — Android Adapter Implementation

**Goal:** Implement Android side against same shared contracts.

- Add Android Firebase adapter implementations.
- Reuse shared user/auth use-cases without behavior forks.
- Validate parity between iOS and Android states (`loading/success/empty/error`).

**Exit criteria**

- Android and iOS pass parity checklist for user/auth flows.
- Shared rules remain single source of truth.

## Phase 5 — Optional Schema Evolution

**Goal:** Evolve user schema only after stable cutover.

- Introduce any new user fields as additive changes.
- Backfill with idempotent migration jobs if needed.
- Keep compatibility layer until all active users are migrated.

**Exit criteria**

- Schema evolution complete with zero user lockout.

## Validation and Delivery Gates

Per phase, validate at the lowest valid layer first:

- Shared unit tests for user/auth business rules.
- iOS ViewModel/service integration tests for adapter wiring.
- Build gates for shared + iOS framework:
  - `./gradlew :shared:allTests`
  - `./gradlew :shared:compileKotlinIosSimulatorArm64 :shared:linkDebugFrameworkIosSimulatorArm64`

Optional broader checks:

- `./gradlew :composeApp:assembleDebug`

## Risk Register (User/Auth)

1. UID drift (new auth flow creates a different Firebase user).
   - Mitigation: enforce identity linking strategy and verify UID on cutover tests.
2. Firestore contract drift (field rename/type mismatch).
   - Mitigation: freeze contract early and use contract tests with production-like fixtures.
3. Rule duplication in platform adapters.
   - Mitigation: keep wrappers adaptation-only; move all defaults/validation to shared.
4. Interop regressions between Kotlin and Swift.
   - Mitigation: SKIE-first bridge usage, stable shared API surface, targeted interop tests.

## Definition of Done

Migration is done when:

- Existing users authenticate with the same Firebase identity.
- Existing users resolve profile from the same Firestore document path.
- User-facing auth/profile behavior remains consistent.
- Shared use-cases own user/auth business logic.
- Platform layers are adapter-only for Firebase integration.
