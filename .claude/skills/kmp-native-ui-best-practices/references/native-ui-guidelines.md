# Native UI Guidelines (Compose + SwiftUI)

## Table of Contents

1. Shared-to-UI Contract
2. Cross-Platform Parity Checks
3. Lifecycle and Event Handling
4. Performance Guardrails
5. Anti-Patterns
6. Engine Parity Checklist

## Shared-to-UI Contract

- Keep UI state shape shared and stable: each screen reads from the same shared `UiState` semantics.
- Keep rendering native: do not force one platform's visual or lifecycle assumptions onto the other.
- Convert shared one-off events into platform-appropriate presentation (snackbar, alert, navigation trigger).
- Treat platform ViewModel as the boundary adapter: ViewModels consume UseCases only, then expose UI-ready state to Compose/SwiftUI.
- Do not import repositories, networking, or persistence directly from platform UI layers.

## Cross-Platform Parity Checks

- Loading behavior matches: skeleton/spinner and disabled actions.
- Error mapping matches: same domain errors produce equivalent user meaning.
- Empty state and retry semantics match.
- Date/time/currency formatting follows locale but preserves same domain intent.
- Analytics and telemetry event names and payload keys are aligned.

## Lifecycle and Event Handling

- Bind shared persistent state as stream/state observation in platform ViewModel.
- Handle one-off events once (avoid replay loops after configuration/lifecycle changes).
- Treat cancellation as control flow for screen-scoped work.
- Keep navigation decisions in platform navigation layer; keep business decisions in shared use-cases.

Platform specifics:

- Android details: `android-architecture.md`
- iOS details: `ios-architecture.md`
- SKIE interop details: `skie-integration.md`

## Performance Guardrails

- Set per-screen targets for first meaningful content and interaction readiness.
- Avoid heavy synchronous transformations on UI threads/actors.
- Keep interop payloads lean (avoid passing oversized collections repeatedly).
- Profile both platforms on shared-heavy screens before release.

## Anti-Patterns

- Shared module imports platform UI frameworks.
- Platform screens mutate shared models directly.
- Coordinators calling repositories/network/database directly instead of going through ViewModel -> UseCase.
- UI reads raw transport/network DTOs.
- Mixed threading assumptions (main-thread updates on one platform, background on another).
- Divergent feature rules hidden in platform view code.
- Maintaining parallel hand-written Swift bridge layers when SKIE can generate and maintain interop automatically.

## Engine Parity Checklist

When shared networking uses different engines per platform (for example OkHttp vs Darwin), verify:

- Timeout behavior parity (`connect`, `request`, `socket`) under identical scenarios.
- Retry/backoff parity for transient failures.
- Auth refresh semantics parity (single refresh, request replay, logout fallback).
- TLS and certificate behavior parity for production and debug builds.
- Error normalization parity before values reach ViewModels.

Keep parity checks in automated tests where feasible, and in release QA otherwise.
