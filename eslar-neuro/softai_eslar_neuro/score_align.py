"""Score one manual against one log with the trained alignment head."""

from __future__ import annotations

import argparse
from pathlib import Path

from softai_eslar_neuro.align_features import encode
from softai_eslar_neuro.engine import NeuroEngine


def read_text(path: Path) -> str:
    if path.is_dir():
        parts = []
        for child in sorted(path.rglob("*")):
            if child.is_file():
                parts.append(child.read_text(encoding="utf-8", errors="replace"))
        return "\n".join(parts)
    return path.read_text(encoding="utf-8", errors="replace")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--docs", required=True)
    parser.add_argument("--log", required=True)
    parser.add_argument("--weights", required=True)
    args = parser.parse_args()
    engine = NeuroEngine()
    engine.load(Path(args.weights))
    score = engine.forward(encode(read_text(Path(args.docs)), read_text(Path(args.log))))
    print(f"{score:.4f}")
    engine.close()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
