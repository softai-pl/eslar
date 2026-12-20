"""Adapter: recorded vendor documents -> canonical ESLAR payloads with labels."""

from __future__ import annotations

import json
from pathlib import Path


class RecordedMap:
    def body(self, source: str, document: str) -> bytes:
        raise NotImplementedError


class JsonPathMap(RecordedMap):
    def __init__(self, path: tuple) -> None:
        self._path = path

    def body(self, source: str, document: str) -> bytes:
        current = json.loads(document)
        for step in self._path:
            current = current[step]
        if current is None:
            raise ValueError(source + " record does not match the canonical contract")
        return str(current).encode("utf-8")


class SyslogMap(RecordedMap):
    def body(self, source: str, document: str) -> bytes:
        pri_end = document.find(">")
        if not document.startswith("<") or pri_end < 2 or pri_end + 2 >= len(document):
            raise ValueError(source + " record does not match the canonical contract")
        if document[pri_end + 1] != "1" or document[pri_end + 2] != " ":
            raise ValueError(source + " record does not match the canonical contract")
        rest = document[pri_end + 3 :]
        position = 0
        for _ in range(5):
            space = rest.find(" ", position)
            if space < 0:
                raise ValueError(source + " record does not match the canonical contract")
            position = space + 1
        if position >= len(rest):
            raise ValueError(source + " record does not match the canonical contract")
        if rest[position] == "-":
            message_at = position + 2
        elif rest[position] == "[":
            end = rest.find("] ", position)
            if end < 0:
                raise ValueError(source + " record does not match the canonical contract")
            message_at = end + 2
        else:
            raise ValueError(source + " record does not match the canonical contract")
        message = rest[message_at:]
        if not message:
            raise ValueError(source + " record does not match the canonical contract")
        return message.encode("utf-8")


class StdoutMap(RecordedMap):
    def body(self, source: str, document: str) -> bytes:
        raw = document.encode("utf-8")
        if not raw:
            raise ValueError(source + " record does not match the canonical contract")
        return raw


MAPS = {
    "otlp": JsonPathMap(("resourceLogs", 0, "scopeLogs", 0, "logRecords", 0, "body", "stringValue")),
    "loki": JsonPathMap(("data", "result", 0, "values", 0, 1)),
    "tempo": JsonPathMap(("resourceSpans", 0, "scopeSpans", 0, "spans", 0, "name")),
    "prometheus": JsonPathMap(("data", "result", 0, "value", 1)),
    "datadog": JsonPathMap(("data", 0, "attributes", "message")),
    "dynatrace": JsonPathMap(("result", "records", 0, "content")),
    "splunk": JsonPathMap(("results", 0, "_raw")),
    "elasticsearch": JsonPathMap(("hits", "hits", 0, "_source", "message")),
    "opensearch": JsonPathMap(("hits", "hits", 0, "_source", "message")),
    "elk": JsonPathMap(("hits", "hits", 0, "_source", "message")),
    "sentry": JsonPathMap((0, "shortId")),
    "cloudwatch": JsonPathMap(("events", 0, "message")),
    "gcp-logging": JsonPathMap(("entries", 0, "textPayload")),
    "azure-monitor": JsonPathMap(("tables", 0, "rows", 0, 0)),
    "syslog": SyslogMap(),
    "journald": JsonPathMap((0, "MESSAGE")),
    "grafana": JsonPathMap((0, "annotations", "summary")),
    "stdout": StdoutMap(),
}


def harvest(path: Path) -> list[tuple[bytes, float]]:
    rows: list[tuple[bytes, float]] = []
    for line in path.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if not line:
            continue
        record = json.loads(line)
        source = record["source"]
        mapper = MAPS.get(source)
        if mapper is None:
            raise ValueError("no recorded map for " + source)
        rows.append((mapper.body(source, record["document"]), float(record["label"])))
    if not rows:
        raise ValueError(f"no recorded documents in {path}")
    return rows
