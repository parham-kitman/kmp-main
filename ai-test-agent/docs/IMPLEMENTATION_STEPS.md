# Implementation Steps

## Phase 0 — Setup (1-2 days)

1. Create runner service skeleton.
2. Add scheduler (`cron`-style hourly trigger, configurable).
3. Add config file (`agent.yaml`) for model, schedule, limits.

Deliverable: one scheduled no-op run writing `agent_run_started` + `agent_run_finished`.

## Phase 1 — Basic Generation + Execution (3-5 days)

1. Read monthly MCP history.
2. Generate 1 new case per run from uncovered path/failure clusters.
3. Execute with deterministic iOS driver.
4. Capture screenshots each N steps and on errors.
5. Emit structured MCP events from this spec.

Deliverable: one complete run with `case_generated`, `step_executed`, and final status.

## Phase 2 — Incident Reporting (2-4 days)

1. Add assertion framework (crash, hang, retry visibility, broken navigation).
2. Create failure signatures and severity mapping.
3. Publish `agent_incident_reported` with repro steps + artifacts.

Deliverable: one reproducible incident report from a seeded failing test.

## Phase 3 — Model Strategy (3-5 days)

1. Keep paid model as baseline planner.
2. Add local Ollama planner path (same output schema).
3. Run A/B mode: paid vs local on identical history window.
4. Record metrics: novelty, repro, false positives, token/runtime cost.

Deliverable: quality comparison report and go/no-go threshold for local model.

## Phase 4 — Stabilization (ongoing)

1. Add retry budget and watchdog timeout.
2. Add flaky detection and quarantine list.
3. Add developer digest summary (daily/weekly).

Deliverable: stable unattended hourly runs with low-noise reports.

## Suggested MVP Config

```yaml
schedule:
  cron: "0 * * * *"
  timezone: "UTC"

runner:
  max_cases: 2
  max_steps_per_case: 20
  max_run_minutes: 20

planner:
  provider: "paid"
  model: "gpt-4.1-mini"

local_planner:
  enabled: false
  provider: "ollama"
  model: "qwen2.5:14b"

reporting:
  mcp_channel: "ios-ai-test-incidents"
  include_screenshots: true
```
