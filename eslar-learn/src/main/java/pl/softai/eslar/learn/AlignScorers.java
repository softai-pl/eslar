package pl.softai.eslar.learn;

import java.nio.file.Path;
import java.util.Map;

/** Factory Method: trained alignment head when weights are supplied, otherwise overlap. */
public final class AlignScorers {
  private AlignScorers() {}

  public static AlignmentScorer open(Map<String, String> flags) {
    String weights = flags.get("align-weights");
    String root = flags.get("neuro-root");
    String docs = flags.get("docs");
    String log = flags.get("log");
    if (weights != null && !weights.isBlank() && root != null && !root.isBlank()
        && docs != null && log != null && java.nio.file.Files.isRegularFile(Path.of(weights))) {
      return new NeuroAlignScorer(
          flags.getOrDefault("python", "python3"),
          Path.of(root),
          Path.of(weights),
          Path.of(docs),
          Path.of(log));
    }
    return new OverlapScorer();
  }
}
