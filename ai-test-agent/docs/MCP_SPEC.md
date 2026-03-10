# MCP Spec (Actionable)

This spec defines structured records for AI-driven iOS test runs.

## 1) Event Types

Use these top-level `event_type` values:

1. `agent_run_started`
2. `agent_case_generated`
3. `agent_step_executed`
4. `agent_assertion_failed`
5. `agent_incident_reported`
6. `agent_run_finished`

## 2) Common Envelope

Every MCP event must include:

```json
{
  "event_type": "agent_run_started",
  "event_version": "1.0",
  "timestamp_utc": "2026-02-20T10:00:00Z",
  "run_id": "run_20260220_100000_ab12",
  "project": "kmp-ios",
  "app_id": "com.example.testkmp",
  "environment": "local",
  "agent": {
    "planner_model": "gpt-4.1-mini",
    "executor": "ios-driver-v1",
    "mode": "hourly"
  }
}
```

Required fields:

- `event_type`
- `event_version`
- `timestamp_utc`
- `run_id`
- `project`
- `app_id`
- `environment`
- `agent`

## 3) Run Started Payload

`event_type = agent_run_started`

```json
{
  "schedule": {
    "trigger": "cron",
    "cron": "0 * * * *",
    "timezone": "UTC"
  },
  "input_window": {
    "history_from": "2026-02-01T00:00:00Z",
    "history_to": "2026-02-20T09:59:59Z"
  },
  "limits": {
    "max_cases": 3,
    "max_steps_per_case": 25,
    "max_run_minutes": 25
  }
}
```

## 4) Case Generated Payload

`event_type = agent_case_generated`

```json
{
  "case_id": "case_search_timeout_01",
  "source_strategy": "gap_from_monthly_history",
  "priority": "high",
  "objective": "Stress search and pagination while network quality fluctuates",
  "seed_from": {
    "related_incident_ids": ["inc_4412", "inc_4479"],
    "coverage_gap": "search+retry+detail_transition"
  },
  "steps_plan": [
    "Launch app",
    "Open AI Models screen",
    "Enter complex query",
    "Paginate repeatedly",
    "Open detail",
    "Return and retry"
  ],
  "assertions": [
    "No crash",
    "No frozen UI > 5s",
    "Error banner has retry action"
  ]
}
```

## 5) Step Executed Payload

`event_type = agent_step_executed`

```json
{
  "case_id": "case_search_timeout_01",
  "step_index": 3,
  "action": "input_text",
  "target": "search_field",
  "input": "stable diffusion image editor realistic",
  "result": "ok",
  "duration_ms": 842,
  "artifacts": {
    "screenshot_id": "img_0003",
    "ui_tree_id": "tree_0003"
  }
}
```

## 6) Assertion Failed Payload

`event_type = agent_assertion_failed`

```json
{
  "case_id": "case_search_timeout_01",
  "assertion": "No frozen UI > 5s",
  "failure_signature": "ui_hang_after_pagination",
  "severity": "high",
  "repro_confidence": 0.78,
  "first_seen_step": 8,
  "evidence": {
    "screenshot_ids": ["img_0007", "img_0008"],
    "ui_tree_ids": ["tree_0007"],
    "log_ids": ["log_0002"]
  }
}
```

## 7) Incident Reported Payload

`event_type = agent_incident_reported`

```json
{
  "incident_id": "inc_20260220_1000_01",
  "case_id": "case_search_timeout_01",
  "title": "UI hang while paginating model search results",
  "severity": "high",
  "summary": "UI became unresponsive after 3 rapid pagination attempts.",
  "repro_steps": [
    "Open AI Models",
    "Search for 'stable diffusion image editor realistic'",
    "Scroll to bottom three times quickly",
    "Observe frozen list and delayed tap response"
  ],
  "expected": "List remains responsive and loading indicator resolves",
  "actual": "List freezes > 5s and ignores taps",
  "suggested_area": ["AIModelsViewModel", "pagination"],
  "artifacts": {
    "screenshots": ["img_0007", "img_0008"],
    "timeline": "trace_001",
    "runner_logs": ["log_0002"]
  }
}
```

## 8) Run Finished Payload

`event_type = agent_run_finished`

```json
{
  "status": "completed",
  "duration_seconds": 911,
  "stats": {
    "cases_generated": 3,
    "cases_executed": 3,
    "incidents_reported": 1,
    "flaky_cases": 1
  }
}
```

## 9) Artifact Minimums

For every incident:

- At least 2 screenshots (`before`, `failure`).
- 1 step timeline trace.
- 1 environment snapshot (device/app/build/model).

## 10) Storage & Retention

- Event logs: JSONL (`1 event per line`).
- Artifact naming: `{run_id}/{case_id}/{artifact_id}`.
- Suggested retention:
  - Raw artifacts: 30 days
  - Incident summaries: 180 days
