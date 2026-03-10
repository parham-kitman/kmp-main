# Vision

## Problem

Manual and scripted tests miss novel interaction paths and regressions in evolving mobile UI.

## Product Vision

Build a local-first AI testing agent that continuously stress-tests iOS app flows, learns from past test history, and produces actionable, reproducible failure reports.

## Core Capabilities

1. **Scheduled runs**: configurable cadence (default every 1 hour).
2. **Memory-aware generation**: reads monthly MCP history and creates new test ideas from gaps/failures.
3. **Autonomous execution**: runs generated scenarios on iOS with bounded retries and safety rails.
4. **Rich evidence capture**: screenshot timeline, step logs, app/device metadata, failure signature.
5. **Developer-ready reporting**: MCP incident records with severity, repro steps, and artifacts.

## Scope Boundaries (MVP)

- iOS only.
- Single app target.
- UI-level testing focus.
- Fail-safe mode: stop after max steps/time.

## Quality Targets

- Reproducibility rate of detected failures >= 70%.
- False-positive incidents <= 20%.
- Mean time from failure to usable report <= 2 minutes.
- At least 1 genuinely new test idea per run window.

## Design Principles

- Deterministic runner, probabilistic planner.
- Schema-first logging (strict MCP event structure).
- Every failure must include at least one reproducible path and artifacts.
- Prefer smaller reliable loops over broad unstable autonomy.
