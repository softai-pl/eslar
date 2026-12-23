"""Strategy (GoF): canonical ESLAR payload -> fixed float vector for the engine."""

from __future__ import annotations

import re

PAYLOAD_DIM = 8
LEXICAL_DIM = 6
FEATURE_DIM = PAYLOAD_DIM + LEXICAL_DIM

_FAULT = re.compile(r"\b(error|failed|fail|fault|panic|exception|denied|deny)\b")
_WARN = re.compile(r"\b(warn|warning)\b")
_SUCCESS = re.compile(r"\b(completed|ready|success|ok)\b")
_ZERO_ERROR = re.compile(r"\b(?:so_)?error:\s*0\b")


class Encoder:
    def encode(self, payload: bytes) -> list[float]:
        raise NotImplementedError


class PayloadEncoder(Encoder):
    def encode(self, payload: bytes) -> list[float]:
        if payload is None:
            payload = b""
        n = len(payload)
        if n == 0:
            return [0.0] * PAYLOAD_DIM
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


class LexicalEncoder(Encoder):
    def encode(self, payload: bytes) -> list[float]:
        if not payload:
            return [0.0] * LEXICAL_DIM
        text = payload.decode("utf-8", errors="replace")
        lowered = _ZERO_ERROR.sub(" ", text.lower())
        padded = f" {lowered} "
        kind = text[:1]
        return [
            1.0 if _FAULT.search(lowered) else 0.0,
            1.0 if _WARN.search(lowered) else 0.0,
            1.0 if _SUCCESS.search(lowered) else 0.0,
            1.0 if kind in {"E", "F"} or text.startswith("E ") or text.startswith("F ") else 0.0,
            1.0 if "sandbox" in lowered or "deny(" in lowered else 0.0,
            min(lowered.count("error"), 4) / 4.0,
        ]


class CompositeEncoder(Encoder):
    def __init__(self, *encoders: Encoder) -> None:
        if not encoders:
            raise ValueError("at least one encoder is required")
        self._encoders = encoders

    def encode(self, payload: bytes) -> list[float]:
        vector: list[float] = []
        for encoder in self._encoders:
            vector.extend(encoder.encode(payload))
        return vector


def default_encoder() -> CompositeEncoder:
    return CompositeEncoder(PayloadEncoder(), LexicalEncoder())
