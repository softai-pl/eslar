import unittest

from softai_eslar_neuro.scorer import LocalScorer


class LocalScorerTest(unittest.TestCase):
    def test_score_is_the_payload_length(self):
        measured = LocalScorer().score(b"abc")
        self.assertEqual(3, measured)


if __name__ == "__main__":
    unittest.main()
