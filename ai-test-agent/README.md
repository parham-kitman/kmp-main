# AI Test Agent (iOS/KMP) — Side Project

This folder is a dedicated side project for an autonomous iOS test agent for your KMP app.

## Goal

Run a configurable local agent (hourly by default) that:

1. Reads recent test history from MCP logs.
2. Generates new test cases that target uncovered or risky paths.
3. Executes those cases on iOS.
4. Collects artifacts on failure (screenshots, step trace, logs, metadata).
5. Publishes structured MCP incident logs for developer review.

## Initial Model Strategy

- Phase 1: Paid/API model for planning + case generation.
- Phase 2: Hybrid (paid + local open-source via Ollama) and compare outputs.
- Phase 3: Fully local model once quality gates are met.

## Stack Decision

Use **Python** for this side project.

Why this is best right now:

- Direct compatibility with Droidrun ecosystem and iOS driver experiments.
- Fast iteration for scheduler + logging + planner loops.
- Easy transition from hardcoded planner to LLM/Ollama planner.
- Strong JSON/YAML and automation tooling for MCP-style pipelines.

## Folder Layout

- `docs/README.md`: Docs index and scope
- `docs/VISION.md`: Product vision and boundaries
- `docs/IMPLEMENTATION_STEPS.md`: Build plan with milestones
- `docs/MCP_SPEC.md`: Actionable MCP schemas for runs/incidents/artifacts

## Non-Goals (for MVP)

- Full replacement for deterministic test suites (XCUITest still required).
- Full autonomous release blocking gate.
- Cross-platform parity from day one.

## Next Step

Implement a minimal runner that can:

- Trigger one scheduled run,
- Load prior-month logs,
- Generate one new test case,
- Execute it,
- Write one MCP incident record with at least one artifact.

## Run the MVP (Hardcoded End-to-End)

From this folder:

```bash
pip install -r requirements.txt
python -m runner.main --config agent.yaml
```

CLI with optional prompt and source app path:

```bash
python -m runner.main \
	--config agent.yaml \
	--prompt "focus on search + pagination stress" \
	--source /Users/parham/Projects/kmp/iosApp
```

Choose backend (`xcode` default, or `droidrun`):

```bash
python -m runner.main --config agent.yaml --backend xcode
python -m runner.main --config agent.yaml --backend droidrun
```

Choose execution mode:

```bash
# Existing tests only (baseline)
python -m runner.main --config agent.yaml --mode existing-only

# Generated tests only
python -m runner.main --config agent.yaml --mode generate-and-run

# Baseline + generated tests (default)
python -m runner.main --config agent.yaml --mode hybrid
```

Scalable baseline setup:

- `target` = app under test (where generated actions run)
- `baseline` = project/scheme used for existing XCTest suite execution

This allows you to keep `iosApp` as the runtime app target while running baseline tests from another Xcode project/scheme.

For Droidrun iOS live runs, set `backend.droidrun_ios_url` in `agent.yaml` to your Portal URL (example: `http://192.168.1.100:8080`).

You can also pass it directly per run:

```bash
python -m runner.main --config agent.yaml --backend droidrun --live --ios-url http://192.168.1.100:8080
```

Run backend commands for real (not dry-run):

```bash
python -m runner.main --config agent.yaml --backend xcode --live
```

Continuous mode (interval from config):

```bash
python -m runner.main --config agent.yaml --loop
```

What it does now:

1. Starts a run and reads last 30 days from MCP JSONL history.
2. Generates a hardcoded-but-history-aware test case.
3. Executes all steps with a deterministic hardcoded executor via selected backend adapter.
4. Writes MCP events and placeholder artifacts into `runs/`.
5. Emits a sample incident so full reporting flow is validated.

## Make It Dynamic Next

1. Replace `runner/planner.py` with LLM planner outputting strict schema.
2. Replace `runner/executor.py` hardcoded actions with real iOS driver calls.
3. Keep `runner/mcp_logger.py` unchanged as stable contract layer.
4. Add dual planner mode (`paid` + `ollama`) in config and compare metrics.

## MVP Contract (as requested)

- Callable from CLI.
- Accepts optional prompt (`--prompt`).
- Accepts source app path (`--source`) for the app to test.
- Supports iOS simulator-oriented backend (`xcode`) and `droidrun` backend.
- Next phase: replace hardcoded steps with generated test writing + real simulator execution assertions.
