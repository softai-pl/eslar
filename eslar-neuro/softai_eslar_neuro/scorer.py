from __future__ import annotations

from pathlib import Path

from softai_eslar_neuro.engine import NeuroEngine
from softai_eslar_neuro.features import default_encoder


class LocalScorer:
    """Length of the payload from this call. Not a production anomaly threshold."""

    def score(self, payload: bytes) -> int:
        return len(payload)


class NeuroScorer:
    """Scores a payload with a trained neuro-network head. Not a production threshold."""

    def __init__(self, weights: str | Path) -> None:
        self._encoder = default_encoder()
        self._engine = NeuroEngine()
        self._engine.load(weights)

    def score(self, payload: bytes) -> float:
        return self._engine.forward(self._encoder.encode(payload))

    def close(self) -> None:
        self._engine.close()
