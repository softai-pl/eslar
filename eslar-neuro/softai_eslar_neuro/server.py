"""gRPC Facade: scores payloads with the trained neuro-network head."""

from __future__ import annotations

import argparse
import os
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import grpc

from softai_eslar_neuro import canonical_event_pb2, canonical_event_pb2_grpc
from softai_eslar_neuro.scorer import NeuroScorer
from softai_eslar_neuro.train import read_samples, train

ROOT = Path(__file__).resolve().parents[1]
DEFAULT_SAMPLES = ROOT / "fixtures" / "recorded_documents.jsonl"
DEFAULT_WEIGHTS = ROOT / "var" / "eslar.weights"


class NeuroScoreServicer(canonical_event_pb2_grpc.NeuroScoreServicer):
    def __init__(self, scorer: NeuroScorer) -> None:
        self._scorer = scorer

    def Score(self, request, context):
        reply = canonical_event_pb2.ScoreReply()
        reply.score = float(self._scorer.score(request.payload))
        return reply


def ensure_weights(weights: Path, samples: Path) -> Path:
    if weights.is_file():
        return weights
    weights.parent.mkdir(parents=True, exist_ok=True)
    engine = train(read_samples(samples), epochs=200, out=weights)
    engine.close()
    return weights


def serve(listen: str, weights: Path) -> grpc.Server:
    scorer = NeuroScorer(weights)
    server = grpc.server(ThreadPoolExecutor(max_workers=4))
    canonical_event_pb2_grpc.add_NeuroScoreServicer_to_server(NeuroScoreServicer(scorer), server)
    bound = server.add_insecure_port(listen)
    if bound == 0:
        raise RuntimeError("eslar-neuro failed to bind " + listen)
    server.start()
    return server


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--listen", default=os.environ.get("ESLAR_NEURO_LISTEN", "127.0.0.1:50051"))
    parser.add_argument("--weights", default=os.environ.get("ESLAR_NEURO_WEIGHTS", str(DEFAULT_WEIGHTS)))
    parser.add_argument("--samples", default=str(DEFAULT_SAMPLES))
    args = parser.parse_args()
    weights = ensure_weights(Path(args.weights), Path(args.samples))
    server = serve(args.listen, weights)
    print(f"eslar-neuro listening on {args.listen} weights {weights}")
    server.wait_for_termination()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
