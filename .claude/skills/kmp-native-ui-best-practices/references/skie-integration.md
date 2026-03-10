# SKIE Integration

## Table of Contents

1. Why Use SKIE
2. Install SKIE
3. Migrate from KMP-NativeCoroutines
4. Configuration Patterns
5. SwiftUI Usage Pattern
6. Verification Checklist
7. API Export Checklist
8. Known Failure Modes and Runbook
9. Upgrade Policy
10. Official Docs

## Why Use SKIE

- Use SKIE to generate Swift-friendly interop for Kotlin `suspend` functions and `Flow`.
- Prefer SKIE instead of hand-written Swift bridge glue to reduce maintenance and drift.
- Keep SKIE focused on interop only: ViewModels and UI remain platform-native while shared modules expose UseCase-facing contracts.

## Install SKIE

Use the official Touchlab plugin setup in Gradle:

```kotlin
// settings.gradle.kts
pluginManagement {
    repositories {
        mavenCentral()
        gradlePluginPortal()
    }
}
```

```kotlin
// shared/build.gradle.kts
plugins {
    kotlin("multiplatform")
    id("co.touchlab.skie") version "<SKIE_VERSION>"
}
```

Then add SKIE to Xcode via Swift Package Manager from generated output:

```swift
// Package.swift
.package(path: "../../shared/build/generated/skie/<framework-name>/swiftpackage")
```

```swift
// target dependencies
.product(name: "SKIE", package: "<package-name>")
```

Use the latest release from SKIE docs/changelog when setting `<SKIE_VERSION>`.

## Migrate from KMP-NativeCoroutines

If the project currently uses KMP-NativeCoroutines:

1. Remove KMP-NativeCoroutines dependencies/plugins.
2. Replace imports:
   - `KMPNativeCoroutinesAsync` -> `SKIE`
   - `KMPNativeCoroutinesCombine` -> `SKIE`
3. Remove wrapper helpers where possible:
   - `asyncSequence(for:)` and `future(for:)` are usually unnecessary.
4. Prefer direct interop:
   - Call Kotlin `suspend` from Swift with `await`.
   - Iterate flows with `for await ... in ...`.
   - Use SKIE flow-to-Combine support only when Combine is specifically required.

## Configuration Patterns

- Keep default features on unless a measurable issue requires override.
- Enable SwiftUI Observing Preview support when preview workflows benefit from it.
- Use group-level feature overrides only for specific packages/modules; avoid broad global toggles.
- Keep configuration centralized in Gradle build logic with comments on non-default flags.

## SwiftUI Usage Pattern

1. Keep shared feature contracts in Kotlin (`StateFlow<UiState>`, `suspend` actions).
2. In SwiftUI, consume SKIE-generated APIs in platform ViewModels first, then expose SwiftUI-ready state.
3. Ensure UI state assignments occur on the main actor.
4. Keep platform navigation and presentation logic in Swift; keep domain decisions in shared Kotlin.

Boundary reminder:

- Keep call direction as `ViewModel -> UseCase -> Repository` and avoid direct repository/network/database usage from SwiftUI layers.

## Verification Checklist

- SKIE plugin applied in the shared KMP module.
- Xcode target links the generated SKIE package.
- `suspend` calls are direct `await` in Swift (no unnecessary wrappers).
- Flow consumption works with structured cancellation on screen exit.
- Migration removed obsolete KMP-NativeCoroutines imports/utilities.

## API Export Checklist

Before exposing shared APIs to Swift:

- Mark expected domain failures with `@Throws` where error propagation is required.
- Keep generic/nullability contracts explicit to avoid Swift-side ambiguity.
- Use stable naming for Swift ergonomics (and avoid accidental symbol/name collisions).
- Prefer immutable value payloads for stream emissions.
- Avoid exposing database/network implementation details; expose UseCase-level contracts.

Interop performance notes:

- Repeated large collection and string bridging can be expensive across Kotlin/ObjC/Swift boundaries.
- Favor incremental/streamed updates over large full-state payloads when possible.

## Known Failure Modes and Runbook

1. iOS link/header generation failures.
    - Symptom: duplicate header/interface or missing generated swiftinterface artifacts.
    - First response: clean derived data/build outputs, rebuild framework target serially, verify SKIE plugin/version matrix.
2. Feature toggle edge-case regressions.
    - Symptom: interop features fail only in certain packages/classes.
    - First response: simplify to global defaults, then reapply group overrides incrementally.
3. Naming collisions.
    - Symptom: generated Swift API conflicts with framework/object symbols.
    - First response: rename conflicting declarations or framework base name; avoid broad default-argument overload expansion.
4. Flow observation lifecycle issues.
    - Symptom: collection unexpectedly stops after view transitions.
    - First response: move collection ownership to platform ViewModel and bind collection lifetime explicitly to screen lifecycle.

## Upgrade Policy

- Upgrade Kotlin and SKIE deliberately as a pair after checking compatibility.
- Avoid beta toolchain adoption in production branches unless required.
- Keep one rollback point per upgrade wave (dependency lockfile/tagged baseline).
- Validate on real iOS and Android devices for release branches, not simulator-only.

## Official Docs

- Overview: https://skie.touchlab.co/
- Installation: https://skie.touchlab.co/Installation
- Migration from KMP-NativeCoroutines: https://skie.touchlab.co/migration/migratefromkmp-nativecoroutines
- Configuration: https://skie.touchlab.co/configuration
- Features: https://skie.touchlab.co/features
