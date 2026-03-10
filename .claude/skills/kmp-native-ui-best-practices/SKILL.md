---
name: kmp-native-ui-best-practices
description: Build and evolve Kotlin Multiplatform (KMP/KMM) applications with native UIs using proven architecture, SKIE-based Swift interop, and delivery practices. Use when implementing or reviewing shared Kotlin modules plus Android Jetpack Compose and iOS SwiftUI screens, state management, platform integrations, module boundaries, testing strategy, or migration from platform-specific code to shared code.
---

# KMP Native UI Best Practices

Design and ship KMP apps with shared business logic and native UI. Keep shared code stable, testable, and platform-agnostic. Keep Android and iOS UI layers idiomatic.

Use SKIE as the default Kotlin-to-Swift interop for iOS-facing `suspend` and `Flow` APIs.

Treat platform ViewModels as the contract boundary:
`Platform UI -> Platform ViewModel -> Shared UseCase -> Repository Interface -> Data Implementation`.

## Task Workflow

1. Classify the request:
   - Cross-platform feature: follow `Feature Workflow`.
   - Bug/inconsistency: follow `Debug Workflow`.
   - Refactor: follow `Architecture Workflow`.
   - PR review: follow `PR Review Workflow`.
2. Load only the minimum references for the task.
3. Implement in the narrowest valid boundary.
4. Validate guardrails before finishing.

## Feature Workflow

1. Define module ownership first.
   - Shared: domain rules, use-cases, repositories, networking, persistence.
   - Platform: UI rendering, navigation, permissions, lifecycle wiring.
2. Define immutable shared state contract (`UiState`) and event contract.
3. Implement or extend shared use-case and repository contracts.
4. Bind shared state into native UI (Compose/SwiftUI).
5. Add tests at the lowest valid layer first (shared unit tests, then platform tests).
6. Confirm delivery gates:
   - No platform API imports in shared modules.
   - Platform ViewModels call UseCases only.
   - Loading/success/empty/error states exist on both platforms.

## Debug Workflow

1. Reproduce on both platforms and capture divergence.
2. Trace from UI action to shared state transition.
3. Verify coroutine/thread and cancellation behavior.
4. Check platform adapter parity (time, locale, storage, network semantics).
5. Fix where the bug originates:
   - Shared for cross-platform logic defects.
   - Platform for rendering/lifecycle/native API defects.
6. For iOS interop issues, validate SKIE configuration before changing shared API design.

## Architecture Workflow

1. Verify dependency direction and module boundaries.
2. Flag boundary leaks (platform code in shared, business logic in UI).
3. Review state consistency, error modeling, and test coverage.
4. Propose minimal phased migration if needed.

## PR Review Workflow

1. Read `references/pr-review-readme.md` first.
2. Classify change scope (shared/iOS/Android/cross-platform) and impacted layers.
3. Run required checks for architecture boundaries, wrapper rules, SKIE interop, and tests.
4. Include required inputs:
   - files reviewed
   - scope classification
   - validation evidence checked
5. Report findings as:
   - Rule violations
   - Validation gaps
   - Compliant checks (brief)
   - Rule coverage matrix (all required rules with Pass/Fail/N.A. + evidence)

## Hard Rules

1. Keep UI native (Compose on Android, SwiftUI on iOS).
2. Keep shared APIs stable and Kotlin-first; avoid hand-written Swift bridge layers when SKIE can generate them.
3. Keep native wrapper services thin:
   - Allowed: type mapping/interp adaptation from shared to platform.
   - Not allowed: cross-platform business defaults, repository/data-source access.
4. Keep shared numeric fields that can exceed `Int32` as `Long` and map to `Int64` in Swift.
5. Keep production services separate from preview/test doubles.
6. Maintain a tested toolchain matrix and upgrade one axis at a time.
7. Treat SQLDelight schema changes as versioned migrations:
   - Keep stable DB file names.
   - Add numbered `.sqm` migrations for each schema evolution.
   - Prefer additive/idempotent changes and validate upgrade paths before release.

## Delivery Checks

1. Run shared and platform tests relevant to the change.
2. After significant iOS interop/shared changes, run:
   - `./gradlew :shared:compileKotlinIosSimulatorArm64 :shared:linkDebugFrameworkIosSimulatorArm64`
3. If Xcode/KMP toolchain mismatch appears:
   - Verify `JAVA_HOME`, clear DerivedData, rebuild shared framework, retry.

## Reference Routing

- Architecture baseline: `references/kmp-architecture.md`
- Cross-platform UI parity rules: `references/native-ui-guidelines.md`
- Android-only patterns: `references/android-architecture.md`
- iOS-only patterns (MVVM-C, actor isolation, paging/cancellation): `references/ios-architecture.md`
- SKIE setup and migration: `references/skie-integration.md`
- Testing strategy and CI gates (readme): `references/testing-architecture-readme.md`
- PR review required checklist (readme): `references/pr-review-readme.md`
- Architecture diagrams (readme): `references/diagrams-readme.md`

## Readme Files To Always Consider

1. Read `references/testing-architecture-readme.md` when adding features, fixing bugs, or reviewing delivery readiness and CI gates.
2. Read `references/pr-review-readme.md` when reviewing a PR or preparing a change for review.
3. Read `references/diagrams-readme.md` when you need a quick visual of runtime flow and source-set ownership.
