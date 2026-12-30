package pl.softai.eslar.learn;

import java.util.HashSet;
import java.util.Set;

/** Local alignment score: Jaccard overlap of documented and observed names. */
public final class OverlapScorer implements AlignmentScorer {
  @Override
  public float score(Manual manual, LogBook logs) {
    if (manual.missing() || logs.components().isEmpty()) {
      return 0f;
    }
    Set<String> documented = new HashSet<>(manual.components());
    Set<String> observed = new HashSet<>(logs.components());
    Set<String> union = new HashSet<>(documented);
    union.addAll(observed);
    if (union.isEmpty()) {
      return 0f;
    }
    documented.retainAll(observed);
    return documented.size() / (float) union.size();
  }
}
