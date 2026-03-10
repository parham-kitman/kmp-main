from __future__ import annotations

import random
import time
from pathlib import Path

from .backend import ExecutionBackend
from .config import AgentConfig
from .mcp_logger import MCPLogger
from .models import ExecutionSummary, TestCase


def run_test_case(
    config: AgentConfig,
    logger: MCPLogger,
    run_id: str,
    run_dir: Path,
    test_case: TestCase,
    backend: ExecutionBackend,
) -> ExecutionSummary:
    step_count = 0
    incident_reported = False
    flaky = False

    for index, step in enumerate(test_case.steps_plan[: config.runner.max_steps_per_case], start=1):
        step_count += 1
        started = time.time()
        backend_result = backend.run_step(step)
        duration_ms = int((time.time() - started) * 1000) + random.randint(20, 120)

        screenshot_id = f"img_{index:04d}"
        ui_tree_id = f"tree_{index:04d}"

        logger.write_artifact(
            run_dir=run_dir,
            case_id=test_case.case_id,
            artifact_id=screenshot_id,
            content=f"Placeholder screenshot for step={index}, action={step}",
            extension="txt",
        )
        logger.write_artifact(
            run_dir=run_dir,
            case_id=test_case.case_id,
            artifact_id=ui_tree_id,
            content=f"Placeholder UI tree for step={index}, action={step}",
            extension="txt",
        )
        command_artifact_id = f"cmd_{index:04d}"
        logger.write_artifact(
            run_dir=run_dir,
            case_id=test_case.case_id,
            artifact_id=command_artifact_id,
            content=(
                f"command={backend_result.command}\n"
                f"ok={backend_result.ok}\n"
                f"output={backend_result.output}\n"
            ),
            extension="log",
        )

        logger.emit(
            run_id=run_id,
            event_type="agent_step_executed",
            payload={
                "case_id": test_case.case_id,
                "step_index": index,
                "action": "hardcoded_action",
                "target": "ios_ui",
                "input": step,
                "result": "ok" if backend_result.ok else "failed",
                "duration_ms": duration_ms,
                "backend": {
                    "provider": config.backend.provider,
                    "command": backend_result.command,
                },
                "artifacts": {
                    "screenshot_id": screenshot_id,
                    "ui_tree_id": ui_tree_id,
                    "command_log_id": command_artifact_id,
                },
            },
        )

    should_fail = bool(test_case.expected_failure_signature)
    if should_fail:
        incident_reported = True
        failure_signature = test_case.expected_failure_signature or "unknown_failure"
        logger.emit(
            run_id=run_id,
            event_type="agent_assertion_failed",
            payload={
                "case_id": test_case.case_id,
                "assertion": "No frozen UI > 5s",
                "failure_signature": failure_signature,
                "severity": "high",
                "repro_confidence": 0.72,
                "first_seen_step": min(5, step_count),
                "evidence": {
                    "screenshot_ids": ["img_0004", f"img_{step_count:04d}"],
                    "ui_tree_ids": [f"tree_{step_count:04d}"],
                    "log_ids": ["log_0001"],
                },
            },
        )
        logger.emit(
            run_id=run_id,
            event_type="agent_incident_reported",
            payload={
                "incident_id": f"inc_{run_id}_{test_case.case_id}",
                "case_id": test_case.case_id,
                "title": "Hardcoded iOS test detected potential UI hang",
                "severity": "high",
                "summary": "Synthetic failure emitted for full workflow validation.",
                "repro_steps": test_case.steps_plan,
                "expected": "UI remains responsive",
                "actual": "Potential freeze observed after stress path",
                "suggested_area": ["AIModelsViewModel", "pagination"],
                "artifacts": {
                    "screenshots": ["img_0004", f"img_{step_count:04d}"],
                    "timeline": "trace_0001",
                    "runner_logs": ["log_0001"],
                },
            },
        )

    return ExecutionSummary(
        case_id=test_case.case_id,
        steps_executed=step_count,
        incident_reported=incident_reported,
        flaky=flaky,
    )
