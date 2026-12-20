package pl.softai.eslar.brain;

import pl.softai.eslar.common.CanonicalEvent;

/** Length of the event body. Used when the neuro head is not linked. */
public final class LengthScorer implements EventScorer {
  @Override
  public float score(CanonicalEvent event) {
    return event.body().length;
  }
}
