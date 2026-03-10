from __future__ import annotations

from datetime import datetime, timezone
from typing import Dict, List
from uuid import uuid4

from .models import TestCase


def _next_case_id(prefix: str = "case") -> str:
    stamp = datetime.now(timezone.utc).strftime("%Y%m%d_%H%M%S")
    return f"{prefix}_{stamp}_{uuid4().hex[:4]}"


def generate_case_from_history(
    events: List[Dict],
    user_prompt: str | None = None,
    app_source: str | None = None,
) -> TestCase:
    recent_incidents = [
        event
        for event in events
        if event.get("event_type") == "agent_incident_reported"
    ]

    source_label = app_source or "iosApp"
    prompt_hint = (user_prompt or "").strip()

    if recent_incidents:
        source_strategy = "mutation_from_recent_incident"
        objective = f"Re-stress prior weak path in {source_label} using query + rapid pagination + detail open/close"
    else:
        source_strategy = "bootstrap_hardcoded"
        objective = f"Baseline stress of AI Models list/search/detail interaction in {source_label}"

    if prompt_hint:
        objective = f"{objective}. Extra instruction: {prompt_hint}"

    return TestCase(
        case_id=_next_case_id("case_ai_models_stress"),
        source_strategy=source_strategy,
        priority="high",
        objective=objective,
        steps_plan=[
            "Launch app",
            "Open AI Models screen",
            "Input search query",
            "Scroll/paginate 3 times",
            "Open model detail",
            "Back to list",
            "Trigger refresh/retry",
        ],
        assertions=[
            "No crash",
            "No frozen UI > 5s",
            "Retry path visible on error",
        ],
        expected_failure_signature="ui_hang_after_pagination",
    )
