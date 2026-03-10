# GenAI Hub v3 → KMP Migration Plan (Phased)

This plan moves GenAI Hub v3 into KMP incrementally, preserving native UI (SwiftUI/Compose) while shifting domain/data logic into `shared`.

## Phase 1 — Foundation

**Goal:** Prepare architecture and contracts for safe migration.

- Confirm dependency direction: `Platform ViewModel/UI -> Shared UseCase -> Shared Repository Contract -> Platform Adapter`.
- Define shared module/package boundaries (`core`, `domain`, `data`) for incoming feature slices.
- Create shared contracts for networking, persistence, secrets/config, and local inference capability.
- Add SKIE-first iOS interop baseline for `suspend` + `Flow/StateFlow` consumption.
- Establish test gates (shared unit tests + basic parity checklist).

**Exit criteria**
- Shared contracts compile on all targets.
- iOS/Android platform adapters can be stubbed against contracts.
- CI/build checks pass for shared compile + tests.

## Phase 2 — AI Models (First Vertical Slice)

**Goal:** Move AI Models business/data logic into shared while keeping UI native.

- Port model list/search/filter/paging logic to shared use-cases.
- Move provider mapping/error normalization (HF/Replicate) into shared.
- Keep platform networking implementation behind adapter contracts.
- Wire iOS ViewModel to shared APIs via SKIE.
- Add Android shell screen consuming the same shared use-cases.

**Exit criteria**
- iOS and Android use the same shared AI Models logic.
- Behavior parity for loading/error/empty/search paths.
- Shared tests cover mappers, reducers/state, and repository behavior.

## Phase 3 — MCP Servers

**Goal:** Migrate MCP catalog aggregation and parsing pipeline to shared.

- Port source aggregation, parsing, dedupe, ranking, and cache fallback logic.
- Keep persistence implementation platform-specific behind shared repository interfaces.
- Keep native UI/navigation unchanged.

**Exit criteria**
- Same curated MCP list semantics on both platforms.
- Shared parsing/merge tests pass with deterministic fixtures.

## Phase 4 — Skills

**Goal:** Move skills catalog/detail parsing and sync behavior into shared.

- Port markdown/index parsing, dedupe, and detail normalization.
- Introduce shared persistence contracts for favorites/recent/metadata as needed.

**Exit criteria**
- Shared skills domain and repository logic consumed from both platforms.
- Platform differences isolated to adapters only.

## Phase 5 — News

**Goal:** Move feed aggregation and normalization logic to shared.

- Port multi-source fetch orchestration and normalization.
- Keep rendering and feed UX native.

**Exit criteria**
- Shared feed use-cases drive both platforms with equivalent behavior.

## Phase 6 — Playground + Local LLM

**Goal:** Introduce cross-platform local inference contract while keeping platform engines native.

- Define shared `LocalInferenceService` contract + capability model.
- iOS adapter: FoundationModels-backed implementation.
- Android adapter: local inference implementation with the same contract.
- Keep chat UI native; share conversation/domain orchestration where stable.

**Exit criteria**
- Contract parity for prompt/response/error/cancellation semantics.
- Platform-specific LLM engines hidden behind adapters.

## Delivery Rules (All Phases)

- Keep UI native (SwiftUI/Compose).
- No platform framework imports in shared Kotlin.
- Shared state is immutable and exposed via `StateFlow`.
- Migrate one vertical slice at a time; each phase must pass build + tests before next phase.
