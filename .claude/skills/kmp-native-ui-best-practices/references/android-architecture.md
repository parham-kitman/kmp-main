# Android Architecture (Compose + AAC ViewModel + Shared UseCases)

## Table of Contents

1. Default Pattern
2. Ownership Boundaries
3. What Comes from Shared
4. Android Responsibilities
5. Navigation Guidance
6. Integration Contract
7. Anti-Patterns

## Default Pattern

- Use Jetpack Compose + AAC ViewModel.
- Keep navigation in Android layer (Navigation Compose or equivalent).
- Keep shared logic behind UseCase contracts.

## Ownership Boundaries

- Composable UI: rendering and local ephemeral UI state.
- AAC ViewModel: collect shared state, expose UI-ready state, dispatch intents.
- Android platform layer: navigation, permissions, notifications, lifecycle wiring.
- Shared Kotlin: domain logic, data orchestration, repositories, networking, persistence.

## What Comes from Shared

- Screen/domain state contracts and reducer behavior.
- UseCases and typed error outcomes.
- Flows for observable state and events.
- Cross-platform business validation.

## Android Responsibilities

- Lifecycle-aware collection in Compose/ViewModel.
- Permission and activity-result APIs.
- Navigation graph and back stack behavior.
- Android-specific telemetry/SDK plumbing.

## Navigation Guidance

- Keep route transitions in Android navigation layer.
- Keep business decisions in shared UseCases.
- Trigger navigation from ViewModel events/intents, not from repository callbacks.

## Integration Contract

- Keep call chain strict: `Composable -> AAC ViewModel -> Shared UseCase`.
- Prevent `Composable` and `ViewModel` from directly using repository/network/db internals.
- Keep mapping from shared models to UI models predictable and testable.

## Anti-Patterns

- ViewModel calling repositories directly.
- Compose screens consuming DTO/network models directly.
- Business rules implemented in composables.
- Platform-specific error semantics that drift from shared domain rules.
