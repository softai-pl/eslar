import tempfile
import unittest
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

import grpc

from softai_eslar_neuro import canonical_event_pb2, canonical_event_pb2_grpc
from softai_eslar_neuro.server import NeuroScoreServicer, ensure_weights
from softai_eslar_neuro.scorer import NeuroScorer

ROOT = Path(__file__).resolve().parents[1]


class ServerTest(unittest.TestCase):
    def test_grpc_scores_a_recorded_payload(self):
        with tempfile.TemporaryDirectory() as tmp:
            weights = ensure_weights(Path(tmp) / "eslar.weights", ROOT / "fixtures" / "recorded_documents.jsonl")
            server = grpc.server(ThreadPoolExecutor(max_workers=2))
            canonical_event_pb2_grpc.add_NeuroScoreServicer_to_server(
                NeuroScoreServicer(NeuroScorer(weights)), server
            )
            port = server.add_insecure_port("127.0.0.1:0")
            self.assertNotEqual(0, port)
            server.start()
            try:
                channel = grpc.insecure_channel(f"127.0.0.1:{port}")
                stub = canonical_event_pb2_grpc.NeuroScoreStub(channel)
                calm = stub.Score(canonical_event_pb2.ScoreRequest(payload=b"request completed in 12 ms")).score
                bad = stub.Score(canonical_event_pb2.ScoreRequest(payload=b"disk full")).score
                self.assertGreater(bad, calm)
                channel.close()
            finally:
                server.stop(0)


if __name__ == "__main__":
    unittest.main()
