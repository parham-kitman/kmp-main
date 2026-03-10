from __future__ import annotations

import argparse
import time
from datetime import datetime, timedelta, timezone

from .backend import build_backend
from .config import AgentConfig, load_agent_config
from .executor import run_test_case
from .mcp_logger import MCPLogger, utc_now_iso
from .planner import generate_case_from_history


def _run_once(
    config: AgentConfig,
    user_prompt: str | None,
    app_source: str,
    mode: str,
) -> None:
    logger = MCPLogger(root=config.artifact_root, config=config)
    run_id, run_dir = logger.new_run()
    started_at = time.time()
    backend = build_backend(config=config, app_source=app_source)

    history_to = datetime.now(timezone.utc)
    history_from = history_to - timedelta(days=30)

    logger.emit(
        run_id=run_id,
        event_type="agent_run_started",
        payload={
            "schedule": {
                "trigger": "interval",
                "interval_minutes": config.schedule.interval_minutes,
                "timezone": config.schedule.timezone,
            },
            "input_window": {
                "history_from": history_from.replace(microsecond=0).isoformat().replace("+00:00", "Z"),
                "history_to": history_to.replace(microsecond=0).isoformat().replace("+00:00", "Z"),
            },
            "limits": {
                "max_cases": config.runner.max_cases,
                "max_steps_per_case": config.runner.max_steps_per_case,
                "max_run_minutes": config.runner.max_run_minutes,
                "mode": mode,
            },
            "target": {
                "platform": config.target.platform,
                "source_path": app_source,
                "bundle_id": config.target.bundle_id,
            },
            "backend": {
                "provider": config.backend.provider,
                "simulator_name": config.backend.simulator_name,
                "dry_run": config.backend.dry_run,
            },
            "prompt": user_prompt,
        },
    )

    recent_events = logger.read_recent_events(days=30)
    summaries = []
    baseline_executed = False
    baseline_passed = False

    if mode in {"existing-only", "hybrid"}:
        baseline_executed = True
        baseline_result = backend.run_existing_tests()
        baseline_passed = baseline_result.ok
        logger.emit(
            run_id=run_id,
            event_type="agent_step_executed",
            payload={
                "case_id": "existing_suite_baseline",
                "step_index": 1,
                "action": "run_existing_tests",
                "target": "xctest",
                "input": "Execute current test suite",
                "result": "ok" if baseline_result.ok else "failed",
                "duration_ms": 0,
                "backend": {
                    "provider": config.backend.provider,
                    "command": baseline_result.command,
                },
                "artifacts": {
                    "command_log_id": "baseline_existing_tests",
                },
            },
        )

        logger.write_artifact(
            run_dir=run_dir,
            case_id="existing_suite_baseline",
            artifact_id="baseline_existing_tests",
            content=(
                f"command={baseline_result.command}\n"
                f"ok={baseline_result.ok}\n"
                f"output={baseline_result.output}\n"
            ),
            extension="log",
        )

    if mode in {"generate-and-run", "hybrid"}:
        for _ in range(config.runner.max_cases):
            test_case = generate_case_from_history(
                recent_events,
                user_prompt=user_prompt,
                app_source=app_source,
            )
            logger.emit(
                run_id=run_id,
                event_type="agent_case_generated",
                payload={
                    "case_id": test_case.case_id,
                    "source_strategy": test_case.source_strategy,
                    "priority": test_case.priority,
                    "objective": test_case.objective,
                    "seed_from": {
                        "related_incident_ids": [],
                        "coverage_gap": "search+pagination+detail",
                    },
                    "steps_plan": test_case.steps_plan,
                    "assertions": test_case.assertions,
                },
            )
            summary = run_test_case(
                config=config,
                logger=logger,
                run_id=run_id,
                run_dir=run_dir,
                test_case=test_case,
                backend=backend,
            )
            summaries.append(summary)

    duration_seconds = int(time.time() - started_at)
    incidents_reported = sum(1 for summary in summaries if summary.incident_reported)
    flaky_cases = sum(1 for summary in summaries if summary.flaky)

    logger.emit(
        run_id=run_id,
        event_type="agent_run_finished",
        payload={
            "status": "completed",
            "duration_seconds": duration_seconds,
            "stats": {
                "baseline_executed": baseline_executed,
                "baseline_passed": baseline_passed,
                "cases_generated": len(summaries),
                "cases_executed": len(summaries),
                "incidents_reported": incidents_reported,
                "flaky_cases": flaky_cases,
            },
            "finished_at": utc_now_iso(),
        },
    )

    print(f"Run complete: {run_id}")
    print(f"Artifacts: {run_dir}")


def _parse_args() -> argparse.Namespace:
    parser = argparse.ArgumentParser(description="AI Test Agent Runner (MVP)")
    parser.add_argument(
        "--config",
        default="agent.yaml",
        help="Path to YAML config file (default: agent.yaml)",
    )
    parser.add_argument(
        "--loop",
        action="store_true",
        help="Run continuously using configured interval_minutes",
    )
    parser.add_argument(
        "--prompt",
        default=None,
        help="Optional instruction to guide case generation for this run",
    )
    parser.add_argument(
        "--source",
        default=None,
        help="App source folder/path to test (default from config.target.source_path)",
    )
    parser.add_argument(
        "--backend",
        choices=["xcode", "droidrun"],
        default=None,
        help="Execution backend override (xcode|droidrun)",
    )
    parser.add_argument(
        "--live",
        action="store_true",
        help="Disable dry-run and execute backend commands for real",
    )
    parser.add_argument(
        "--ios-url",
        default=None,
        help="iOS Portal URL for Droidrun backend (example: http://192.168.1.100:8080)",
    )
    parser.add_argument(
        "--mode",
        choices=["existing-only", "generate-and-run", "hybrid"],
        default=None,
        help="Execution mode: run current tests only, generated tests only, or both",
    )
    return parser.parse_args()


def main() -> None:
    args = _parse_args()
    base_config = load_agent_config(args.config)
    config = AgentConfig(
        project=base_config.project,
        app_id=base_config.app_id,
        environment=base_config.environment,
        schedule=base_config.schedule,
        runner=base_config.runner,
        planner=base_config.planner,
        reporting=base_config.reporting,
        target=base_config.target,
        backend=(
            type(base_config.backend)(
                provider=args.backend or base_config.backend.provider,
                simulator_name=base_config.backend.simulator_name,
                dry_run=False if args.live else base_config.backend.dry_run,
                droidrun_ios_url=args.ios_url or base_config.backend.droidrun_ios_url,
            )
        ),
        baseline=base_config.baseline,
        artifact_root=base_config.artifact_root,
    )
    app_source = args.source or config.target.source_path

    selected_mode = args.mode or config.runner.mode

    if not args.loop:
        _run_once(config, user_prompt=args.prompt, app_source=app_source, mode=selected_mode)
        return

    while True:
        _run_once(config, user_prompt=args.prompt, app_source=app_source, mode=selected_mode)
        sleep_seconds = max(1, config.schedule.interval_minutes) * 60
        print(f"Sleeping for {sleep_seconds}s until next run...")
        time.sleep(sleep_seconds)


if __name__ == "__main__":
    main()
