"""Strategy (GoF): canonical ESLAR payload -> fixed float vector for the engine."""

from __future__ import annotations

FEATURE_DIM = 8


class PayloadEncoder:
    def encode(self, payload: bytes) -> list[float]:
        if payload is None:
            payload = b""
        n = len(payload)
        if n == 0:
            return [0.0] * FEATURE_DIM
        printable = sum(1 for b in payload if 32 <= b < 127)
        newlines = payload.count(10)
        high = sum(1 for b in payload if b >= 128)
        quarters = [0, 0, 0, 0]
        for b in payload:
            quarters[min(3, b // 64)] += 1
        scale = float(n)
        return [
            min(n, 512) / 512.0,
            quarters[0] / scale,
            quarters[1] / scale,
            quarters[2] / scale,
            quarters[3] / scale,
            printable / scale,
            newlines / scale,
            high / scale,
        ]
