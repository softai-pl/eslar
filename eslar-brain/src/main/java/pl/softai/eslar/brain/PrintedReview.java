package pl.softai.eslar.brain;

import java.util.List;

/** Prints Consensus notes and stops. */
public final class PrintedReview implements ReviewSink {
  @Override
  public List<String> publish(List<String> notes) {
    if (notes == null) {
      throw new IllegalArgumentException("notes are required");
    }
    return List.copyOf(notes);
  }
}
