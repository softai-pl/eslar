package pl.softai.eslar.brain;

import pl.softai.eslar.common.CanonicalEvent;

/** Strategy (GoF): one read of the event that Consensus will review. */
public interface EventSource {
  CanonicalEvent read();
}
