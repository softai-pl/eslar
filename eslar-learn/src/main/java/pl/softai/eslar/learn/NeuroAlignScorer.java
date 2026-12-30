package pl.softai.eslar.learn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;

/** Bridge (GoF): trained alignment head scores the same manual and logs. */
public final class NeuroAlignScorer implements AlignmentScorer {
  private final String python;
  private final Path neuroRoot;
  private final Path weights;
  private final Path docs;
  private final Path logs;

  public NeuroAlignScorer(String python, Path neuroRoot, Path weights, Path docs, Path logs) {
    this.python = python;
    this.neuroRoot = neuroRoot;
    this.weights = weights;
    this.docs = docs;
    this.logs = logs;
  }

  @Override
  public float score(Manual manual, LogBook book) {
    try {
      Process process = new ProcessBuilder(
          python,
          "-m",
          "softai_eslar_neuro.score_align",
          "--docs",
          docs.toString(),
          "--log",
          logs.toString(),
          "--weights",
          weights.toString())
          .directory(neuroRoot.toFile())
          .redirectErrorStream(true)
          .start();
      String out = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8).trim();
      int code = process.waitFor();
      if (code != 0) {
        throw new IllegalStateException("align head failed: " + out);
      }
      return Float.parseFloat(out.lines().reduce((a, b) -> b).orElse(out));
    } catch (IOException | InterruptedException failed) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("align head failed: " + failed.getMessage(), failed);
    }
  }
}
