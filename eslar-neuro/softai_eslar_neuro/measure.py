"""Hold-out measurement for a trained ESLAR head. Not a production calibration claim."""

from __future__ import annotations

import argparse
from pathlib import Path

from softai_eslar_neuro.scorer import NeuroScorer
from softai_eslar_neuro.train import read_samples, train


def split(samples: list[tuple[bytes, float]], every: int = 5) -> tuple[list[tuple[bytes, float]], list[tuple[bytes, float]]]:
    train_rows: list[tuple[bytes, float]] = []
    holdout: list[tuple[bytes, float]] = []
    for index, row in enumerate(samples):
        if index % every == 0:
            holdout.append(row)
        else:
            train_rows.append(row)
    if not train_rows or not holdout:
        raise ValueError("need both train and hold-out rows")
    return train_rows, holdout


def confusion(scorer: NeuroScorer, rows: list[tuple[bytes, float]], threshold: float = 0.5) -> dict[str, float]:
    tp = fp = tn = fn = 0
    fault_scores: list[float] = []
    calm_scores: list[float] = []
    for payload, label in rows:
        score = scorer.score(payload)
        predicted = 1.0 if score >= threshold else 0.0
        if label >= 0.5:
            fault_scores.append(score)
            if predicted >= 0.5:
                tp += 1
            else:
                fn += 1
        else:
            calm_scores.append(score)
            if predicted >= 0.5:
                fp += 1
            else:
                tn += 1
    total = tp + fp + tn + fn
    precision = tp / (tp + fp) if tp + fp else 0.0
    recall = tp / (tp + fn) if tp + fn else 0.0
    return {
        "n": float(total),
        "tp": float(tp),
        "fp": float(fp),
        "tn": float(tn),
        "fn": float(fn),
        "accuracy": (tp + tn) / total if total else 0.0,
        "precision": precision,
        "recall": recall,
        "fault_mean": sum(fault_scores) / len(fault_scores) if fault_scores else 0.0,
        "calm_mean": sum(calm_scores) / len(calm_scores) if calm_scores else 0.0,
    }


def measure(samples: list[tuple[bytes, float]], epochs: int, out: Path) -> dict[str, float]:
    train_rows, holdout = split(samples)
    engine = train(train_rows, epochs, out)
    engine.close()
    scorer = NeuroScorer(out)
    try:
        return confusion(scorer, holdout)
    finally:
        scorer.close()


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--samples", required=True)
    parser.add_argument("--out", required=True)
    parser.add_argument("--epochs", type=int, default=200)
    args = parser.parse_args()
    report = measure(read_samples(Path(args.samples)), args.epochs, Path(args.out))
    print(
        "holdout n={n:.0f} acc={accuracy:.3f} precision={precision:.3f} recall={recall:.3f} "
        "fault_mean={fault_mean:.3f} calm_mean={calm_mean:.3f} "
        "tp={tp:.0f} fp={fp:.0f} tn={tn:.0f} fn={fn:.0f}".format(**report)
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
