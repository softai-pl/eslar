import tempfile
import unittest
from pathlib import Path

from softai_eslar_neuro.align_features import ALIGN_DIM, encode
from softai_eslar_neuro.engine import NeuroEngine
from softai_eslar_neuro.train_align import samples, train


class AlignTest(unittest.TestCase):
    def test_encoder_width_is_stable(self):
        self.assertEqual(ALIGN_DIM, len(encode("`querier` ready", "querier ready")))

    def test_train_separates_aligned_and_missing_docs(self):
        with tempfile.TemporaryDirectory() as tmp:
            out = Path(tmp) / "align.weights"
            engine = train(120, out)
            aligned = engine.forward(encode(*samples()[0][:2]))
            missing = engine.forward(encode(*samples()[3][:2]))
            engine.close()
            self.assertGreater(aligned, missing)
            loaded = NeuroEngine()
            loaded.load(out)
            self.assertGreater(loaded.forward(encode(*samples()[0][:2])), 0.5)
            loaded.close()
