package pl.softai.eslar.learn;

/** Strategy (GoF) + Bridge to the neuro head: score how well logs match documentation. */
public interface AlignmentScorer {
  float score(Manual manual, LogBook logs);
}
