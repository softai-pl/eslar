"""Strategy (GoF): documentation plus logs -> alignment vector for the engine."""

from __future__ import annotations

import re

ALIGN_DIM = 6
_TOKEN = re.compile(r"[A-Za-z][A-Za-z0-9._-]{2,}")
_FAULT = re.compile(r"\b(error|failed|fail|fault|panic|exception|denied)\b")


def names(text: str) -> set[str]:
    return {token.lower() for token in _TOKEN.findall(text or "")}


def encode(docs: str, logs: str) -> list[float]:
    documented = names(docs)
    observed = names(logs)
    silent = documented - observed
    undocumented = observed - documented
    union = documented | observed
    overlap = (len(documented & observed) / len(union)) if union else 0.0
    return [
        0.0 if (docs or "").strip() else 1.0,
        0.0 if (logs or "").strip() else 1.0,
        len(silent) / max(1, len(documented)),
        len(undocumented) / max(1, len(observed)),
        overlap,
        1.0 if _FAULT.search((logs or "").lower()) else 0.0,
    ]
