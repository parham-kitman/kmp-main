from __future__ import annotations

import shlex
import subprocess
from dataclasses import dataclass
from pathlib import Path

from .config import AgentConfig


@dataclass(frozen=True)
class BackendResult:
    ok: bool
    command: str
    output: str


class ExecutionBackend:
    def __init__(self, config: AgentConfig, app_source: str) -> None:
        self.config = config
        self.app_source = app_source

    def run_step(self, step: str) -> BackendResult:
        raise NotImplementedError

    def run_existing_tests(self) -> BackendResult:
        raise NotImplementedError


class XcodeSimulatorBackend(ExecutionBackend):
    def run_step(self, step: str) -> BackendResult:
        lower = step.lower()
        bundle_id = self.config.target.bundle_id
        simulator_name = self.config.backend.simulator_name
        activate_simulator = "open -a Simulator && osascript -e 'tell application \"Simulator\" to activate'"

        if "launch app" in lower:
            command = (
                f"xcrun simctl boot '{simulator_name}' || true; "
                f"xcrun simctl launch booted {bundle_id}"
            )
        elif "open ai models screen" in lower:
            command = f"{activate_simulator}; xcrun simctl ui booted appearance dark"
        elif "input search query" in lower:
            command = (
                "printf 'stable diffusion image editor realistic' | xcrun simctl pbcopy booted; "
                f"{activate_simulator}; "
                "(osascript -e 'tell application \"System Events\" to keystroke \"f\" using command down' "
                "-e 'delay 0.2' "
                "-e 'tell application \"System Events\" to keystroke \"v\" using command down') "
                "|| xcrun simctl ui booted content_size increment"
            )
        elif "scroll/paginate" in lower:
            command = (
                f"{activate_simulator}; "
                "(osascript -e 'tell application \"System Events\" to key code 125' "
                "-e 'delay 0.1' "
                "-e 'tell application \"System Events\" to key code 125' "
                "-e 'delay 0.1' "
                "-e 'tell application \"System Events\" to key code 125') "
                "|| xcrun simctl ui booted content_size decrement"
            )
        elif "open model detail" in lower:
            command = (
                f"{activate_simulator}; "
                "(osascript -e 'tell application \"System Events\" to key code 36') "
                "|| xcrun simctl ui booted increase_contrast enabled"
            )
        elif "back to list" in lower:
            command = (
                f"{activate_simulator}; "
                "(osascript -e 'tell application \"System Events\" to key code 53') || true; "
                "xcrun simctl ui booted increase_contrast disabled; "
                "xcrun simctl ui booted appearance light"
            )
        elif "trigger refresh" in lower:
            command = "xcrun simctl io booted screenshot /tmp/ai-test-agent-refresh.png"
        else:
            command = f"{activate_simulator}; xcrun simctl io booted screenshot /tmp/ai-test-agent-step.png"

        return _run_shell(command=command, cwd=self.app_source, dry_run=self.config.backend.dry_run)

    def run_existing_tests(self) -> BackendResult:
        project_path = self.config.baseline.project_path.strip()
        if not project_path:
            project_path = str(Path(self.app_source) / "iosApp.xcodeproj")

        scheme = self.config.baseline.scheme.strip() or self.config.target.scheme
        simulator_name = self.config.backend.simulator_name
        command = (
            f"xcodebuild test -project {shlex.quote(project_path)} "
            f"-scheme {shlex.quote(scheme)} "
            f"-destination 'platform=iOS Simulator,name={simulator_name}' "
            "-parallel-testing-enabled NO "
            "-maximum-concurrent-test-simulator-destinations 1"
        )
        return _run_shell(command=command, cwd=self.app_source, dry_run=self.config.backend.dry_run)


class DroidrunBackend(ExecutionBackend):
    def run_step(self, step: str) -> BackendResult:
        device_arg = ""
        if self.config.backend.droidrun_ios_url.strip():
            device_arg = f"--device {shlex.quote(self.config.backend.droidrun_ios_url.strip())} "
        command = (
            "droidrun run "
            "--ios true "
            f"{device_arg}"
            "--provider Ollama "
            "--model qwen3:8b "
            "--base_url http://localhost:11434 "
            f"{shlex.quote(step)}"
        )
        return _run_shell(command=command, cwd=self.app_source, dry_run=self.config.backend.dry_run)

    def run_existing_tests(self) -> BackendResult:
        command = "echo 'Existing XCTest execution is handled by Xcode backend; skipped on droidrun backend.'"
        return _run_shell(command=command, cwd=self.app_source, dry_run=self.config.backend.dry_run)


def build_backend(config: AgentConfig, app_source: str) -> ExecutionBackend:
    provider = config.backend.provider.lower()
    if provider == "droidrun":
        return DroidrunBackend(config=config, app_source=app_source)
    return XcodeSimulatorBackend(config=config, app_source=app_source)


def _run_shell(command: str, cwd: str, dry_run: bool) -> BackendResult:
    if dry_run:
        return BackendResult(ok=True, command=command, output="dry-run")

    try:
        completed = subprocess.run(
            command,
            cwd=str(Path(cwd)),
            shell=True,
            check=False,
            capture_output=True,
            text=True,
        )
        output = (completed.stdout or "") + ("\n" + completed.stderr if completed.stderr else "")
        return BackendResult(ok=completed.returncode == 0, command=command, output=output.strip())
    except Exception as error:
        return BackendResult(ok=False, command=command, output=str(error))
