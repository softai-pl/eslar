import tempfile
import unittest
from pathlib import Path

from softai_eslar_neuro.engine import NeuroEngine
from softai_eslar_neuro.features import FEATURE_DIM, LexicalEncoder, PayloadEncoder, default_encoder
from softai_eslar_neuro.measure import confusion, split
from softai_eslar_neuro.recorded import harvest
from softai_eslar_neuro.scorer import NeuroScorer
from softai_eslar_neuro.train import train


ROOT = Path(__file__).resolve().parents[1]


class TrainTest(unittest.TestCase):
    def test_encoder_width_is_stable(self):
        vector = default_encoder().encode(b"disk full")
        self.assertEqual(FEATURE_DIM, len(vector))
        self.assertEqual(8, len(PayloadEncoder().encode(b"disk full")))
        lexical = LexicalEncoder().encode(b"E disk full")
        self.assertEqual(0.0, lexical[0])
        self.assertEqual(1.0, lexical[3])
        fault = LexicalEncoder().encode(b"returned with error permission denied")
        self.assertEqual(1.0, fault[0])
        quiet = LexicalEncoder().encode(b"so_error: 0 svc/tc: 0")
        self.assertEqual(0.0, quiet[0])

    def test_recorded_documents_become_canonical_payloads(self):
        samples = harvest(ROOT / "fixtures" / "recorded_documents.jsonl")
        bodies = {payload for payload, _ in samples}
        self.assertIn(b"disk full", bodies)
        self.assertIn(b"checkout", bodies)
        self.assertIn(b"request completed in 12 ms", bodies)
        labels = {label for _, label in samples}
        self.assertEqual({0.0, 1.0}, labels)

    def test_train_separates_recorded_payloads(self):
        samples = harvest(ROOT / "fixtures" / "recorded_documents.jsonl")
        with tempfile.TemporaryDirectory() as tmp:
            weights = Path(tmp) / "eslar.weights"
            engine = train(samples, epochs=80, out=weights)
            engine.close()
            scorer = NeuroScorer(weights)
            calm = scorer.score(b"request completed in 12 ms")
            bad = scorer.score(b"disk full")
            self.assertGreater(bad, calm)
            self.assertTrue(weights.is_file())

    def test_relu_head_roundtrips_through_saved_weights(self):
        engine = NeuroEngine()
        engine.create_relu([FEATURE_DIM, 12, 1], seed=7)
        before = engine.forward(default_encoder().encode(b"disk full"))
        with tempfile.TemporaryDirectory() as tmp:
            weights = Path(tmp) / "relu.weights"
            engine.save(weights)
            engine.close()
            loaded = NeuroEngine()
            loaded.load(weights)
            after = loaded.forward(default_encoder().encode(b"disk full"))
            loaded.close()
        self.assertAlmostEqual(before, after, places=5)

    def test_engine_abi_is_present(self):
        engine = NeuroEngine()
        self.assertTrue(engine.abi().startswith("1."))

    def test_holdout_keeps_recorded_order(self):
        samples = harvest(ROOT / "fixtures" / "recorded_documents.jsonl")
        train_rows, holdout = split(samples)
        self.assertTrue(train_rows)
        self.assertTrue(holdout)
        with tempfile.TemporaryDirectory() as tmp:
            weights = Path(tmp) / "eslar.weights"
            engine = train(train_rows, epochs=80, out=weights)
            engine.close()
            scorer = NeuroScorer(weights)
            report = confusion(scorer, holdout)
            self.assertGreater(report["fault_mean"], report["calm_mean"])
            scorer.close()


if __name__ == "__main__":
    unittest.main()
