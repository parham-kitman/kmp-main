# ADR-0001: KMP boundaries and dependency direction

- Status: Accepted
- Date: 2026-02-19
- Owners: Mobile Team

## Context

We are preparing a large KMP project with native UI (Android Compose + iOS SwiftUI).
The current codebase is a starter template, and we need explicit boundaries before pilot implementation.

## Decision

We adopt a pragmatic Clean Architecture adapted for KMP:

- Shared Kotlin owns business logic and state contracts.
- Native Android/iOS owns rendering, navigation, permissions, and OS integrations.
- Shared package boundaries in `shared/src/commonMain/kotlin/com/example/testkmp`:
  - `core`: cross-cutting abstractions/utilities.
  - `domain`: entities, use-cases, business contracts.
  - `data`: repository implementations, mapping, data sources.

Dependency direction:

- Platform UI -> Shared facade -> Domain -> Data/adapters.
- Shared modules/packages must not depend on Android/iOS UI frameworks.

Interop decision:

- SKIE is the default iOS interop for `suspend` and `Flow`.
- Avoid manual Swift bridge layers unless a specific limitation is proven.

## Consequences

- Positive:
  - clearer ownership and lower architecture drift risk.
  - easier parallel Android/iOS delivery with shared behavior.
  - better testability of business logic.
- Negative / tradeoffs:
  - upfront structure work before feature coding.
  - stricter review rules required to preserve boundaries.
- Risks:
  - over-abstraction if we create too many interfaces too early.

## Alternatives Considered

1. Keep single shared package without boundaries.
2. Full multi-module split immediately (`:shared:core`, `:shared:domain`, `:shared:data`).
3. Move most UI logic to shared Compose Multiplatform.

We selected package-level boundary first, then module split when complexity justifies it.

## Rollout Plan

- Phase 1: create package skeleton and document rules.
- Phase 2: build pilot #1 with enforced boundary checks.
- Phase 3: split into separate Gradle modules if package boundaries prove stable.

## Exit / Revisit Criteria

Revisit this ADR if:

- platform-specific logic exceeds planned native boundaries,
- package boundaries become insufficient for team scale,
- SKIE constraints force a different interop strategy.
