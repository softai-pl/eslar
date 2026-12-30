"""Train the ESLAR documentation-alignment head."""

from __future__ import annotations

import argparse
from pathlib import Path

from softai_eslar_neuro.align_features import ALIGN_DIM, encode
from softai_eslar_neuro.engine import NeuroEngine


def samples() -> list[tuple[str, str, float]]:
    return [
        ("`querier` answers reads. `ingester` writes chunks.", "querier ready\ningester wrote chunk\n", 1.0),
        ("`querier` answers reads. `ingester` writes chunks.", "querier ready\n", 0.4),
        ("`querier` answers reads.", "compactor disk full error\n", 0.1),
        ("", "disk full error\n", 0.0),
        ("Loki query_range API.", "loki query_range completed\n", 0.9),
    ]


def extra_samples(path: Path) -> list[tuple[str, str, float]]:
    rows: list[tuple[str, str, float]] = []
    if path is None or not path.is_file():
        return rows
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line or line.startswith("#"):
            continue
        label, docs, logs = line.split("\t", 2)
        rows.append((docs, logs, float(label)))
    return rows


def train(epochs: int, out: Path, extra: Path | None = None) -> NeuroEngine:
    engine = NeuroEngine()
    engine.create_relu([ALIGN_DIM, 8, 1], seed=11)
    rows = samples() + extra_samples(extra)
    for _ in range(epochs):
        for docs, logs, label in rows:
            engine.train_bce(encode(docs, logs), label, learning_rate=0.25)
    engine.save(out)
    return engine


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", required=True)
    parser.add_argument("--epochs", type=int, default=200)
    parser.add_argument("--extra")
    args = parser.parse_args()
    extra = Path(args.extra) if args.extra else None
    engine = train(args.epochs, Path(args.out), extra)
    aligned = engine.forward(encode(*samples()[0][:2]))
    missing = engine.forward(encode(*samples()[3][:2]))
    print(f"aligned {aligned:.3f} missing {missing:.3f} saved {args.out}")
    engine.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
