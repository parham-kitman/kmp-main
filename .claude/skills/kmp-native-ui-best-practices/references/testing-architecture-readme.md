# KMP Testing Architecture README

## Purpose

Define a practical, scalable testing strategy for this repo's KMP architecture:

- Shared modules in Kotlin (`core`, `performance`, `wellness`, `admin`)
- Platform-owned ViewModels and native UI (Compose + SwiftUI)
- SKIE interop boundary for iOS

The goal is to maximize confidence with fast feedback first, then progressively slower/high-fidelity validation. Keep architecture boundary rules in `kmp-architecture.md`.

## Table of Contents

1. Current Baseline (Observed)
2. Testing Principles
3. Target Test Pyramid
4. Coverage Responsibilities by Layer
5. Recommended Test Layout
6. CI Pipeline (Recommended)
7. Performance and Reliability Testing
8. PR Review Evidence Mapping
9. Definition of Done (Testing)
10. Flake Policy
11. Rollout Plan for This Repo
12. Anti-Patterns

## Current Baseline (Observed)

- Shared unit tests exist in `shared/src/commonTest`.
- Android has minimal local unit test coverage in `composeApp/src/androidUnitTest`.
- No iOS unit/UI test layer is currently defined in this repo.
- No explicit interop contract test layer is documented yet.

## Testing Principles

1. Test at the smallest valid boundary first.
2. Keep business-rule tests in shared Kotlin.
3. Keep lifecycle/rendering tests in platform-native test suites.
4. Prefer deterministic tests (fake clock, fake storage, fake network).
5. Treat flaky tests as defects, not noise.
6. Keep cross-platform business defaults/rules tested in shared, not in native wrapper tests.

## Target Test Pyramid

1. **Shared Unit Tests (largest layer)**
   - UseCases, reducers, repository logic, error mapping, auth/session rules.
   - Location: `shared/src/commonTest`.
   - Tooling: `kotlin.test`, `kotlinx-coroutines-test`.

2. **Shared Integration Tests (medium layer)**
   - Ktor client plugin behavior (timeouts, retries, auth refresh).
   - SQLDelight migration/query behavior with test drivers.
   - `expect/actual` adapter contract behavior via injected fakes.

3. **Interop Contract Tests (medium-small layer)**
   - Verify SKIE-facing API stability assumptions:
     - `@Throws` propagation behavior.
     - Flow cancellation semantics.
     - Nullability and naming expectations for critical APIs.
   - Verify native wrapper contract stays adaptation-only:
     - wrapper maps shared models/errors correctly.
     - wrapper does not redefine shared business defaults/rules.
   - Validate boundary contracts before UI-level tests.

4. **Platform ViewModel Tests (medium-small layer)**
   - Android AAC ViewModel tests in local JVM tests.
   - iOS ViewModel tests with Swift Testing/XCTest for async behavior.

5. **UI Tests (smallest, highest fidelity)**
   - Android Compose instrumentation tests (`androidTest`) for critical user flows.
   - iOS UI tests (`XCUI`) for smoke flows and release-critical paths.
   - Keep UI test suite lean and scenario-focused.

## Coverage Responsibilities by Layer

- Shared layer must cover:
  - Domain correctness
  - Error/loading/empty transitions
  - Data mapping and retry semantics
  - Cancellation and concurrency invariants

- Platform layer must cover:
  - Rendering correctness
  - Lifecycle integration
  - Navigation and platform interactions
  - Accessibility-critical flows
  - Wrapper adaptation behavior (mapping and interop normalization only)

## Recommended Test Layout

- Shared Kotlin:
  - `shared/src/commonTest/kotlin/...`
  - Optional platform-specific shared tests:
    - `shared/src/androidUnitTest/kotlin/...` (if introduced)
    - `shared/src/iosTest/kotlin/...` (if introduced)

- Android app:
  - Local: `composeApp/src/androidUnitTest/kotlin/...`
  - Instrumented UI: `composeApp/src/androidInstrumentedTest/kotlin/...` (or `androidTest` per module config)

- iOS app:
  - Unit: `iosApp/...Tests` target
  - UI: `iosApp/...UITests` target

## CI Pipeline (Recommended)

1. **Fast gate (PR required)**
   - `:shared:compileKotlinMetadata`
   - `:shared:allTests`
   - Android local unit tests

2. **Medium gate (PR required for feature changes)**
   - Shared integration tests
   - Android Compose UI smoke tests (small set)

3. **Release gate (pre-merge to release/main branch)**
   - iOS unit tests
   - iOS XCUI smoke tests
   - Performance checks for critical screens

## Performance and Reliability Testing

- Add regression checks for:
  - App cold start (Android + iOS)
  - Shared-heavy screen load time
  - Memory growth and GC pause behavior on iOS

- For Kotlin/Native-heavy scenarios:
  - Track GC pauses with signposts when diagnosing regressions.
  - Avoid `Dispatchers.Main` in native unit tests unless explicitly mocked.

## PR Review Evidence Mapping

When reviewing PRs, make testing evidence explicit and align it with `pr-review-readme.md`:

1. List tests/evidence checked per changed layer (shared, iOS, Android, interop).
2. Map evidence into the PR rule coverage matrix (`Pass/Fail/N.A.` with file/test references).
3. If a rule is `N.A.`, include a short reason.

## Definition of Done (Testing)

A feature is not done unless:

1. Shared business logic has unit coverage for success + failure paths.
2. At least one integration-level test validates cross-layer behavior for risky flows.
3. Android and iOS UI states (loading/error/empty/success) are validated.
4. Wrapper behavior changes include adaptation-focused tests (and no duplicated business-rule tests in wrapper layer).
5. No new flaky tests are introduced.

## Flake Policy

- Quarantine only with issue + owner + expiry date.
- Fix or delete flaky tests within one sprint.
- Keep flaky test rate near zero for required gates.

## Rollout Plan for This Repo

### Phase 1 (Immediate)

- Expand shared unit tests around current facades/use-cases.
- Replace placeholder Android unit test with real ViewModel/use-case tests.

### Phase 2

- Introduce Android Compose UI smoke tests for top 2-3 critical flows.
- Add shared integration tests for networking and persistence seams.

### Phase 3

- Add iOS unit tests for platform ViewModels.
- Add iOS UI smoke tests for primary journey.

### Phase 4

- Add performance regression checks and interop contract tests for high-risk APIs.

## Anti-Patterns

- Relying on UI tests to validate business rules.
- Testing repositories directly from platform ViewModels.
- Re-implementing shared business defaults in wrapper tests instead of shared tests.
- Excessive snapshot-style assertions with low behavioral value.
- Non-deterministic time/network tests without controlled test doubles.
