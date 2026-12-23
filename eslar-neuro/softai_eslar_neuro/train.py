"""Train the ESLAR anomaly head on recorded canonical payloads."""

from __future__ import annotations

import argparse
from pathlib import Path

from softai_eslar_neuro.engine import NeuroEngine
from softai_eslar_neuro.features import FEATURE_DIM, default_encoder
from softai_eslar_neuro.recorded import harvest


def read_samples(path: Path) -> list[tuple[bytes, float]]:
    if path.suffix == ".jsonl":
        return harvest(path)
    rows: list[tuple[bytes, float]] = []
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        label, payload = line.split("\t", 1)
        rows.append((payload.encode("utf-8"), float(label)))
    if not rows:
        raise ValueError(f"no samples in {path}")
    return rows


def train(samples: list[tuple[bytes, float]], epochs: int, out: Path) -> NeuroEngine:
    encoder = default_encoder()
    engine = NeuroEngine()
    engine.create_relu([FEATURE_DIM, 12, 1], seed=7)
    for _ in range(epochs):
        for payload, label in samples:
            engine.train_bce(encoder.encode(payload), label, learning_rate=0.25)
    engine.save(out)
    return engine


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--samples", required=True)
    parser.add_argument("--out", required=True)
    parser.add_argument("--epochs", type=int, default=200)
    args = parser.parse_args()
    engine = train(read_samples(Path(args.samples)), args.epochs, Path(args.out))
    print(f"abi {engine.abi()} saved {args.out}")
    engine.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
