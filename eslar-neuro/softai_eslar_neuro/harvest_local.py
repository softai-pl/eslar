"""Collect local node logs into the recorded-document contract."""

from __future__ import annotations

import argparse
import json
import re
import subprocess
from pathlib import Path


class LocalLogSource:
    def lines(self) -> list[str]:
        raise NotImplementedError


class MacUnifiedLog(LocalLogSource):
    def __init__(self, minutes: int) -> None:
        self._minutes = minutes

    def lines(self) -> list[str]:
        raw = subprocess.check_output(
            ["/usr/bin/log", "show", "--last", f"{self._minutes}m", "--style", "compact"],
            text=True,
            stderr=subprocess.DEVNULL,
        )
        return raw.splitlines()


class FileLog(LocalLogSource):
    def __init__(self, path: Path) -> None:
        self._path = path

    def lines(self) -> list[str]:
        return self._path.read_text(encoding="utf-8", errors="replace").splitlines()


def message_of(line: str) -> tuple[str, str] | None:
    text = line.strip()
    if not text or text.startswith("Timestamp") or "<private>" in text:
        return None
    parts = text.split(" ", 4)
    if len(parts) == 5 and parts[2] in {"Df", "E", "F", "A", "I", "C"}:
        return parts[2], parts[4]
    return "Df", text


class LocalLabel:
    def of(self, kind: str, message: str) -> int:
        raise NotImplementedError


class FaultLabel(LocalLabel):
    _fault = re.compile(r"\b(error|failed|fail|fault|panic|exception|denied|deny)\b")
    _zero_error = re.compile(r"\b(?:so_)?error:\s*0\b")

    def of(self, kind: str, message: str) -> int:
        if kind in {"E", "F"}:
            return 1
        lowered = self._zero_error.sub(" ", message.lower())
        return 1 if self._fault.search(lowered) else 0


def harvest(source: LocalLogSource, limit: int) -> list[dict]:
    labeler = FaultLabel()
    rows: list[dict] = []
    seen: set[str] = set()
    calm = 0
    fault = 0
    for line in source.lines():
        parsed = message_of(line)
        if parsed is None:
            continue
        kind, message = parsed
        message = message.strip()
        if len(message) < 8 or message in seen:
            continue
        label = labeler.of(kind, message)
        if label == 1 and fault >= limit:
            continue
        if label == 0 and calm >= limit:
            continue
        seen.add(message)
        rows.append({"source": "stdout", "label": label, "document": f"{kind} {message}"})
        if label == 1:
            fault += 1
        else:
            calm += 1
        if calm >= limit and fault >= limit:
            break
    if not rows:
        raise ValueError("local log source produced no usable messages")
    return rows


def write_jsonl(rows: list[dict], path: Path) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open("w", encoding="utf-8") as out:
        for row in rows:
            out.write(json.dumps(row, ensure_ascii=False) + "\n")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--out", required=True)
    parser.add_argument("--minutes", type=int, default=30)
    parser.add_argument("--file")
    parser.add_argument("--limit", type=int, default=40)
    args = parser.parse_args()
    source: LocalLogSource = FileLog(Path(args.file)) if args.file else MacUnifiedLog(args.minutes)
    rows = harvest(source, args.limit)
    write_jsonl(rows, Path(args.out))
    faults = sum(1 for row in rows if row["label"] == 1)
    print(f"wrote {len(rows)} local events ({faults} fault, {len(rows) - faults} calm) to {args.out}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
