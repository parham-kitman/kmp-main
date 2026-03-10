# SKIE Baseline Integration

Date: 2026-02-19

## What is done

- SKIE plugin version is pinned in version catalog: `0.10.10`.
- Root build logic declares SKIE plugin alias.
- Shared module applies SKIE plugin.
- Shared smoke API is available for interop checks:
   - `SkieSmokeFacade.loadPlatformSummary()` (`suspend`)
   - `SkieSmokeFacade.observeHeartbeat()` (`Flow`)

## What remains (manual / Xcode side)

1. Build iOS framework from Gradle so SKIE generated artifacts are produced.
2. Add generated SKIE Swift package to the iOS Xcode target.
3. Verify smoke path in iOS app:
   - Call one shared `suspend` function via Swift `await`.
   - Consume one shared `Flow` via `for await` in SwiftUI `task`.

## Verification Checklist

- SKIE plugin resolved successfully during Gradle configuration.
- No legacy KMP-NativeCoroutines wrappers are introduced.
- SKIE remains the single iOS interop path for shared async APIs.

## Playground Interop Notes (2026-02-21)

- Keep Foundation Models integration in iOS app layer adapters, not in shared Kotlin source sets.
- Route iOS Playground feature flow through shared use-cases using a thin adapter registration bridge.
- For `suspend` protocol surfaces exposed to Swift, SKIE/ObjC bridging can require completion-handler shaped conformance methods in addition to async conveniences.
- If selector conflicts appear (`respondRequest:completionHandler:` style collisions), keep one Objective-C-visible method and make async helper methods `@nonobjc` when needed.
- After interop signature changes, re-run:
   - `./gradlew :shared:compileKotlinIosSimulatorArm64 :shared:linkDebugFrameworkIosSimulatorArm64`
