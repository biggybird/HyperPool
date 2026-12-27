"""HyperPool CLI: inspect providers and validate/plan portable jobs."""

import argparse
import json
import sys
from pathlib import Path

from . import __version__
from .providers import PROVIDERS
from .spec import load_spec


def _available(spec: dict) -> list[str]:
    requirements = spec["requirements"]
    wants_gpu = bool(requirements.get("gpu_preferred", False)) or requirements.get("min_vram_gb", 0) > 0
    preferred = spec.get("routing", {}).get("priority", list(PROVIDERS))
    candidates = []
    for name in preferred:
        provider = PROVIDERS.get(name)
        if provider and (not wants_gpu or provider.gpu):
            candidates.append(name)
    return candidates


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(prog="hp", description="HyperPool best-effort job tooling")
    parser.add_argument("--version", action="version", version=f"HyperPool {__version__}")
    commands = parser.add_subparsers(dest="command", required=True)
    commands.add_parser("providers", help="list known provider workload fits")
    validate = commands.add_parser("validate", help="validate a JSON job spec")
    validate.add_argument("spec", type=Path)
    plan = commands.add_parser("plan", help="show candidate providers for a job spec")
    plan.add_argument("spec", type=Path)
    args = parser.parse_args(argv)

    if args.command == "providers":
        for key, provider in PROVIDERS.items():
            traits = ", ".join(x for x, enabled in (("GPU capable", provider.gpu), ("batch friendly", provider.batch)) if enabled) or "CPU"
            print(f"{key:16} {traits}: {provider.notes}")
        print("\nLive availability and remaining quotas are not known by this command.")
        return 0

    try:
        spec = load_spec(args.spec)
    except ValueError as exc:
        print(f"hp: {exc}", file=sys.stderr)
        return 2
    if args.command == "validate":
        print(f"Valid job spec: {spec['job_id']}")
        return 0

    candidates = _available(spec)
    print(f"Job: {spec['job_id']} ({spec['project_name']})")
    print("Candidate order: " + (" -> ".join(candidates) if candidates else "none"))
    print("This is a capability-based plan only; it does not check login, quota, queues, or live GPU availability.")
    if spec["execution"].get("total_chunks", 1) > 1:
        print("Chunks are declared by the job; HyperPool does not yet split or resume work.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
