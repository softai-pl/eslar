package pl.softai.eslar.learn;

import java.util.List;

/** Null Object: lessons are stored, and no neuro root or weight path was supplied. */
public final class SkipTrainer implements AlignTrainer {
  @Override
  public List<String> retrain() {
    return List.of("neuro: lesson stored, head not retrained");
  }
}
