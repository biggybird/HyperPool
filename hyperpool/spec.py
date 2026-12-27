"""Job specification parsing and validation."""

import json
from pathlib import Path
from typing import Any


REQUIRED_TOP_LEVEL = {"job_id", "project_name", "requirements", "execution"}


def load_spec(path: str | Path) -> dict[str, Any]:
    try:
        value = json.loads(Path(path).read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError) as exc:
        raise ValueError(f"cannot read JSON job spec: {exc}") from exc
    if not isinstance(value, dict):
        raise ValueError("job spec must be a JSON object")
    validate_spec(value)
    return value


def validate_spec(spec: dict[str, Any]) -> None:
    missing = sorted(REQUIRED_TOP_LEVEL - spec.keys())
    if missing:
        raise ValueError("missing required fields: " + ", ".join(missing))
    for key in ("job_id", "project_name"):
        if not isinstance(spec[key], str) or not spec[key].strip():
            raise ValueError(f"{key} must be a non-empty string")
    requirements = spec["requirements"]
    execution = spec["execution"]
    if not isinstance(requirements, dict):
        raise ValueError("requirements must be an object")
    if not isinstance(execution, dict):
        raise ValueError("execution must be an object")
    if not isinstance(execution.get("command"), str) or not execution["command"].strip():
        raise ValueError("execution.command must be a non-empty string")
    vram = requirements.get("min_vram_gb", 0)
    if not isinstance(vram, (int, float)) or isinstance(vram, bool) or vram < 0:
        raise ValueError("requirements.min_vram_gb must be a non-negative number")
    if "gpu_preferred" in requirements and not isinstance(requirements["gpu_preferred"], bool):
        raise ValueError("requirements.gpu_preferred must be a boolean")
    chunks = execution.get("total_chunks", 1)
    if not isinstance(chunks, int) or isinstance(chunks, bool) or chunks < 1:
        raise ValueError("execution.total_chunks must be a positive integer")
