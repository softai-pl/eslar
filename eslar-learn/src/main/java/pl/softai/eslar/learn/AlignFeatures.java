package pl.softai.eslar.learn;

import java.util.HashSet;
import java.util.Set;

/** Feature vector for the documentation-alignment head. Width is ALIGN_DIM. */
public final class AlignFeatures {
  public static final int ALIGN_DIM = 6;

  private AlignFeatures() {}

  public static float[] of(Manual manual, LogBook logs) {
    Set<String> documented = new HashSet<>(manual.components());
    Set<String> observed = new HashSet<>(logs.components());
    Set<String> silent = new HashSet<>(documented);
    silent.removeAll(observed);
    Set<String> undocumented = new HashSet<>(observed);
    undocumented.removeAll(documented);
    float doc = Math.max(1, documented.size());
    float log = Math.max(1, observed.size());
    return new float[] {
      manual.missing() ? 1f : 0f,
      logs.text().isBlank() ? 1f : 0f,
      silent.size() / doc,
      undocumented.size() / log,
      new OverlapScorer().score(manual, logs),
      logs.text().toLowerCase().contains("error") || logs.text().toLowerCase().contains("fail") ? 1f : 0f
    };
  }
}
