from __future__ import annotations

from dataclasses import dataclass
from pathlib import Path
from typing import Any, Dict


@dataclass(frozen=True)
class ScheduleConfig:
    interval_minutes: int = 60
    timezone: str = "UTC"


@dataclass(frozen=True)
class RunnerLimits:
    max_cases: int = 2
    max_steps_per_case: int = 20
    max_run_minutes: int = 20
    mode: str = "hybrid"


@dataclass(frozen=True)
class PlannerConfig:
    provider: str = "paid"
    model: str = "gpt-4.1-mini"


@dataclass(frozen=True)
class ReportingConfig:
    mcp_channel: str = "ios-ai-test-incidents"
    include_screenshots: bool = True


@dataclass(frozen=True)
class TargetConfig:
    platform: str = "ios"
    source_path: str = "iosApp"
    bundle_id: str = "com.example.testkmp"
    scheme: str = "iOSApp"


@dataclass(frozen=True)
class BackendConfig:
    provider: str = "xcode"
    simulator_name: str = "iPhone 16"
    dry_run: bool = True
    droidrun_ios_url: str = ""


@dataclass(frozen=True)
class BaselineConfig:
    project_path: str = ""
    scheme: str = ""


@dataclass(frozen=True)
class AgentConfig:
    project: str = "kmp-ios"
    app_id: str = "com.example.testkmp"
    environment: str = "local"
    schedule: ScheduleConfig = ScheduleConfig()
    runner: RunnerLimits = RunnerLimits()
    planner: PlannerConfig = PlannerConfig()
    reporting: ReportingConfig = ReportingConfig()
    target: TargetConfig = TargetConfig()
    backend: BackendConfig = BackendConfig()
    baseline: BaselineConfig = BaselineConfig()
    artifact_root: str = "runs"


def _load_yaml(path: Path) -> Dict[str, Any]:
    try:
        import yaml
    except ImportError as error:
        raise RuntimeError(
            "PyYAML is required. Install dependencies with: pip install -r requirements.txt"
        ) from error

    content = path.read_text(encoding="utf-8")
    raw = yaml.safe_load(content) or {}
    if not isinstance(raw, dict):
        raise ValueError("Config must be a YAML mapping/object.")
    return raw


def load_agent_config(path: str) -> AgentConfig:
    cfg_path = Path(path)
    if not cfg_path.exists():
        return AgentConfig()

    raw = _load_yaml(cfg_path)

    schedule_raw = raw.get("schedule", {})
    runner_raw = raw.get("runner", {})
    planner_raw = raw.get("planner", {})
    reporting_raw = raw.get("reporting", {})
    target_raw = raw.get("target", {})
    backend_raw = raw.get("backend", {})
    baseline_raw = raw.get("baseline", {})

    schedule = ScheduleConfig(
        interval_minutes=int(schedule_raw.get("interval_minutes", 60)),
        timezone=str(schedule_raw.get("timezone", "UTC")),
    )
    runner = RunnerLimits(
        max_cases=int(runner_raw.get("max_cases", 2)),
        max_steps_per_case=int(runner_raw.get("max_steps_per_case", 20)),
        max_run_minutes=int(runner_raw.get("max_run_minutes", 20)),
        mode=str(runner_raw.get("mode", "hybrid")),
    )
    planner = PlannerConfig(
        provider=str(planner_raw.get("provider", "paid")),
        model=str(planner_raw.get("model", "gpt-4.1-mini")),
    )
    reporting = ReportingConfig(
        mcp_channel=str(reporting_raw.get("mcp_channel", "ios-ai-test-incidents")),
        include_screenshots=bool(reporting_raw.get("include_screenshots", True)),
    )
    target = TargetConfig(
        platform=str(target_raw.get("platform", "ios")),
        source_path=str(target_raw.get("source_path", "iosApp")),
        bundle_id=str(target_raw.get("bundle_id", "com.example.testkmp")),
        scheme=str(target_raw.get("scheme", "iOSApp")),
    )
    backend = BackendConfig(
        provider=str(backend_raw.get("provider", "xcode")),
        simulator_name=str(backend_raw.get("simulator_name", "iPhone 16")),
        dry_run=bool(backend_raw.get("dry_run", True)),
        droidrun_ios_url=str(backend_raw.get("droidrun_ios_url", "")),
    )
    baseline = BaselineConfig(
        project_path=str(baseline_raw.get("project_path", "")),
        scheme=str(baseline_raw.get("scheme", "")),
    )

    return AgentConfig(
        project=str(raw.get("project", "kmp-ios")),
        app_id=str(raw.get("app_id", "com.example.testkmp")),
        environment=str(raw.get("environment", "local")),
        schedule=schedule,
        runner=runner,
        planner=planner,
        reporting=reporting,
        target=target,
        backend=backend,
        baseline=baseline,
        artifact_root=str(raw.get("artifact_root", "runs")),
    )
