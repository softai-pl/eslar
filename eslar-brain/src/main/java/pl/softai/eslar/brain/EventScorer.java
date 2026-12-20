package pl.softai.eslar.brain;

import pl.softai.eslar.common.CanonicalEvent;

/** Strategy (GoF): one score for a canonical event. */
public interface EventScorer {
  float score(CanonicalEvent event);
}
