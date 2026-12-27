"""Provider facts used for honest, best-effort planning.

These entries describe broad workload fit, not live capacity or entitlement.
Provider limits and terms can change; the CLI deliberately does not invent
quota or availability numbers.
"""

from dataclasses import dataclass


@dataclass(frozen=True)
class Provider:
    name: str
    gpu: bool
    batch: bool
    notes: str


PROVIDERS = {
    "kaggle": Provider(
        "Kaggle Notebooks", True, True,
        "GPU access is queued and quota-limited; use only for supported notebook workloads.",
    ),
    "colab": Provider(
        "Google Colab", True, False,
        "Free resources are not guaranteed; interactive notebook use is the intended fit.",
    ),
    "huggingface": Provider(
        "Hugging Face Spaces", True, False,
        "ZeroGPU is request-oriented and quota-limited, not a general-purpose worker.",
    ),
    "github-actions": Provider(
        "GitHub Actions", False, True,
        "Use for CPU-side packaging or stitching; hosted runners are not GPU workers.",
    ),
    "byo": Provider(
        "BYO worker", True, True,
        "Capacity depends on hardware and connectivity you control.",
    ),
}
