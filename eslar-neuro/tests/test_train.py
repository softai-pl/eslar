import tempfile
import unittest
from pathlib import Path

from softai_eslar_neuro.engine import NeuroEngine
from softai_eslar_neuro.features import FEATURE_DIM, PayloadEncoder
from softai_eslar_neuro.scorer import NeuroScorer
from softai_eslar_neuro.train import read_samples, train


ROOT = Path(__file__).resolve().parents[1]


class TrainTest(unittest.TestCase):
    def test_encoder_width_is_stable(self):
        vector = PayloadEncoder().encode(b"disk full")
        self.assertEqual(FEATURE_DIM, len(vector))

    def test_train_separates_fixture_payloads(self):
        samples = read_samples(ROOT / "fixtures" / "samples.csv")
        with tempfile.TemporaryDirectory() as tmp:
            weights = Path(tmp) / "eslar.weights"
            engine = train(samples, epochs=80, out=weights)
            engine.close()
            scorer = NeuroScorer(weights)
            calm = scorer.score(b"request completed in 12 ms")
            bad = scorer.score(b"ERROR disk full")
            self.assertGreater(bad, calm)
            self.assertTrue(weights.is_file())

    def test_engine_abi_is_present(self):
        engine = NeuroEngine()
        self.assertTrue(engine.abi().startswith("1."))


if __name__ == "__main__":
    unittest.main()
