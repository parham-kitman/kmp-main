# KMP PR Review README

## Purpose

Provide a single required review checklist for pull requests in this KMP architecture.

Use this file for PR reviews, then load deeper docs only when needed:

- `kmp-architecture.md`
- `ios-architecture.md`
- `android-architecture.md`
- `testing-architecture-readme.md`
- `skie-integration.md`

## Review Flow

1. Classify change scope:
   - Shared-only
   - iOS-only
   - Android-only
   - Cross-platform
2. Identify impacted layers:
   - UI/ViewModel
   - UseCase/domain
   - Repository/data source/parsing/network
   - Interop (SKIE)
3. Apply required checks below.
4. Produce findings by severity.
5. Confirm required validation evidence.

## Required Inputs

Before finalizing a review, always provide:

1. Files reviewed (explicit path list or changed-area summary).
2. Scope classification (`shared`, `ios`, `android`, `cross-platform`).
3. Validation evidence checked:
   - tests
   - build/compile evidence
   - manual verification notes (if applicable)

## Required Checks

### 1) Architecture Boundaries

- Shared modules do not import platform UI/framework APIs.
- Platform ViewModels call shared UseCases directly or via thin native wrappers.
- Native wrappers are adaptation-only:
  - Allowed: mapping/nullability/date/number interop adaptation.
  - Not allowed: cross-platform business defaults/rules, repository/network/data-source access.
- Call chain stays valid:
  - `ViewModel -> UseCase -> Repository Interface -> Repository Implementation -> Data Source`.

### 2) Shared Domain and Data

- Business rules and defaults that must match across platforms stay in shared code.
- DTO/transport types do not leak into platform UI contracts.
- Errors are normalized at data/use-case boundaries.
- Cancellation is treated as control flow (not surfaced as user-facing failure unless intentional).

### 3) Native UI Layers

- iOS:
  - MVVM-C boundaries hold (Coordinator for navigation only).
  - `@MainActor`/actor-isolation rules respected.
  - Paging/cancellation guardrails present for list screens.
- Android:
  - Compose + AAC ViewModel boundaries hold.
  - Navigation and permission flows remain platform-local.

### 4) SKIE Interop

- Shared APIs exposed to Swift remain stable and Kotlin-first.
- No unnecessary hand-written bridge layers where SKIE should handle interop.
- Any SKIE feature toggles/overrides are scoped and justified.

### 5) Testing and Validation

- Tests exist at the lowest valid layer first.
- Shared logic changes include shared unit coverage for success + failure paths.
- Risky UI/state changes include platform ViewModel/UI validation evidence.
- CI gates match change scope (fast/medium/release as applicable).

## Findings Format

Report against required checks only:

1. Rule violations
2. Validation gaps
3. Compliant checks (brief)
4. Rule coverage matrix

Each finding should include:

- Severity (`High`, `Medium`, `Low`)
- File/path reference
- Why this violates the architecture/testing contract
- Smallest valid fix

## Rule Coverage Matrix (Required)

Include a matrix covering all required checks, even when there are no violations.

Use this format:

| Rule Area | Rule | Status | Evidence/File References |
|---|---|---|---|
| Architecture Boundaries | `<rule>` | `Pass/Fail/N.A.` | `<path(s) or test/build evidence>` |

Notes:

- Use `N.A.` only with a brief reason.
- Any `Fail` entry must have a matching item in `Rule violations`.
- Reviews are incomplete if any required rule is missing from the matrix.

## Merge Criteria

Approve only when:

1. No required-check violations remain for the changed scope.
2. Required validation evidence is present for the changed layers.
