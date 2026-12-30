package pl.softai.eslar.learn;

import java.nio.file.Path;
import java.util.Map;

/** Factory Method: retrain when the neuro root, weights, and lesson file are all supplied. */
public final class AlignTrainers {
  private AlignTrainers() {}

  public static AlignTrainer open(Map<String, String> flags) {
    String root = flags.get("neuro-root");
    String weights = flags.get("align-weights");
    String lessons = flags.get("teach-out");
    if (root != null && !root.isBlank() && weights != null && !weights.isBlank()
        && lessons != null && !lessons.isBlank()) {
      return new NeuroTrainer(
          flags.getOrDefault("python", "python3"),
          Path.of(root),
          Path.of(weights),
          Path.of(lessons));
    }
    return new SkipTrainer();
  }
}
