import tempfile
import unittest
from pathlib import Path

from softai_eslar_neuro.harvest_local import FileLog, harvest
from softai_eslar_neuro.recorded import harvest as harvest_recorded


class HarvestLocalTest(unittest.TestCase):
    def test_file_log_becomes_labeled_stdout_documents(self):
        with tempfile.TemporaryDirectory() as tmp:
            source = Path(tmp) / "node.log"
            source.write_text(
                "2026-12-20 21:00:00.000 Df kernel[1:2] cache warm and ready\n"
                "2026-12-20 21:00:01.000 E kernel[1:2] disk full on volume\n"
                "2026-12-20 21:00:02.000 Df kernel[1:2] <private>\n",
                encoding="utf-8",
            )
            rows = harvest(FileLog(source), limit=10)
            bodies = {row["document"] for row in rows}
            self.assertIn("Df cache warm and ready", bodies)
            self.assertIn("E disk full on volume", bodies)
            labels = {row["document"]: row["label"] for row in rows}
            self.assertEqual(0, labels["Df cache warm and ready"])
            self.assertEqual(1, labels["E disk full on volume"])
            recorded = Path(tmp) / "local.jsonl"
            recorded.write_text(
                "\n".join(
                    '{"source":"stdout","label":%d,"document":"%s"}' % (row["label"], row["document"])
                    for row in rows
                )
                + "\n",
                encoding="utf-8",
            )
            samples = harvest_recorded(recorded)
            self.assertEqual(len(rows), len(samples))

    def test_zero_error_counter_is_not_a_fault(self):
        with tempfile.TemporaryDirectory() as tmp:
            source = Path(tmp) / "node.log"
            source.write_text(
                "2026-12-20 21:00:00.000 Df kernel[1:2] so_error: 0 svc/tc: 0 flow: 0x1\n"
                "2026-12-20 21:00:01.000 Df kernel[1:2] returned with error permission denied\n",
                encoding="utf-8",
            )
            rows = harvest(FileLog(source), limit=10)
            labels = {row["document"]: row["label"] for row in rows}
            self.assertEqual(0, labels["Df so_error: 0 svc/tc: 0 flow: 0x1"])
            self.assertEqual(1, labels["Df returned with error permission denied"])
            recorded = Path(tmp) / "local.jsonl"
            recorded.write_text(
                "\n".join(
                    '{"source":"stdout","label":%d,"document":"%s"}' % (row["label"], row["document"])
                    for row in rows
                )
                + "\n",
                encoding="utf-8",
            )
            samples = harvest_recorded(recorded)
            self.assertEqual(len(rows), len(samples))


if __name__ == "__main__":
    unittest.main()
