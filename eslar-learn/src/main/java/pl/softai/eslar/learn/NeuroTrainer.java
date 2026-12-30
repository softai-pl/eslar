package pl.softai.eslar.learn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;

/** Bridge (GoF): train the documentation-alignment head from the lesson file. */
public final class NeuroTrainer implements AlignTrainer {
  private final String python;
  private final Path neuroRoot;
  private final Path weights;
  private final Path lessons;

  public NeuroTrainer(String python, Path neuroRoot, Path weights, Path lessons) {
    this.python = python;
    this.neuroRoot = neuroRoot;
    this.weights = weights;
    this.lessons = lessons;
  }

  @Override
  public List<String> retrain() {
    try {
      Process process = new ProcessBuilder(
          python,
          "-m",
          "softai_eslar_neuro.train_align",
          "--out",
          weights.toString(),
          "--extra",
          lessons.toString(),
          "--epochs",
          "80")
          .directory(neuroRoot.toFile())
          .redirectErrorStream(true)
          .start();
      String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
      int code = process.waitFor();
      if (code != 0) {
        throw new IllegalStateException("align train failed: " + out);
      }
      return List.of("neuro: retrained " + weights);
    } catch (IOException | InterruptedException failed) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("align train failed: " + failed.getMessage(), failed);
    }
  }
}
