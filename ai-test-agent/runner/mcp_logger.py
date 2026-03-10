from __future__ import annotations

import json
from dataclasses import asdict
from datetime import datetime, timedelta, timezone
from pathlib import Path
from typing import Any, Dict, List, Tuple
from uuid import uuid4

from .config import AgentConfig


def utc_now_iso() -> str:
    return datetime.now(timezone.utc).replace(microsecond=0).isoformat().replace("+00:00", "Z")


class MCPLogger:
    def __init__(self, root: str, config: AgentConfig) -> None:
        self.root = Path(root)
        self.config = config
        self.logs_dir = self.root / "logs"
        self.logs_dir.mkdir(parents=True, exist_ok=True)

    def new_run(self) -> Tuple[str, Path]:
        stamp = datetime.now(timezone.utc).strftime("%Y%m%d_%H%M%S")
        run_id = f"run_{stamp}_{uuid4().hex[:4]}"
        run_dir = self.root / run_id
        run_dir.mkdir(parents=True, exist_ok=True)
        (run_dir / "artifacts").mkdir(parents=True, exist_ok=True)
        return run_id, run_dir

    def emit(self, run_id: str, event_type: str, payload: Dict[str, Any]) -> None:
        event = {
            "event_type": event_type,
            "event_version": "1.0",
            "timestamp_utc": utc_now_iso(),
            "run_id": run_id,
            "project": self.config.project,
            "app_id": self.config.app_id,
            "environment": self.config.environment,
            "agent": {
                "planner_model": self.config.planner.model,
                "executor": "hardcoded-ios-executor-v1",
                "mode": "scheduled",
            },
            "payload": payload,
        }

        logs_file = self.logs_dir / "events.jsonl"
        with logs_file.open("a", encoding="utf-8") as handle:
            handle.write(json.dumps(event, ensure_ascii=False) + "\n")

    def write_artifact(
        self,
        run_dir: Path,
        case_id: str,
        artifact_id: str,
        content: str,
        extension: str = "txt",
    ) -> str:
        case_dir = run_dir / "artifacts" / case_id
        case_dir.mkdir(parents=True, exist_ok=True)
        file_name = f"{artifact_id}.{extension}"
        artifact_path = case_dir / file_name
        artifact_path.write_text(content, encoding="utf-8")
        return str(artifact_path.relative_to(run_dir))

    def read_recent_events(self, days: int = 30, max_events: int = 2000) -> List[Dict[str, Any]]:
        logs_file = self.logs_dir / "events.jsonl"
        if not logs_file.exists():
            return []

        threshold = datetime.now(timezone.utc) - timedelta(days=days)
        events: List[Dict[str, Any]] = []

        with logs_file.open("r", encoding="utf-8") as handle:
            for line in handle:
                line = line.strip()
                if not line:
                    continue
                try:
                    event = json.loads(line)
                except json.JSONDecodeError:
                    continue

                raw_ts = event.get("timestamp_utc")
                try:
                    event_dt = datetime.fromisoformat(raw_ts.replace("Z", "+00:00"))
                except Exception:
                    continue

                if event_dt >= threshold:
                    events.append(event)

        return events[-max_events:]
