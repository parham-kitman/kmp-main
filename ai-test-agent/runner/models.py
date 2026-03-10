from __future__ import annotations

from dataclasses import dataclass
from typing import List


@dataclass(frozen=True)
class TestCase:
    case_id: str
    source_strategy: str
    priority: str
    objective: str
    steps_plan: List[str]
    assertions: List[str]
    expected_failure_signature: str | None = None


@dataclass(frozen=True)
class ExecutionSummary:
    case_id: str
    steps_executed: int
    incident_reported: bool
    flaky: bool
