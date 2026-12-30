package pl.softai.eslar.gateway;

import java.util.List;

/** Holds the last Consensus notes for the console page. */
public final class ReviewBoard {
  private List<String> notes = List.of();

  public synchronized void remember(List<String> next) {
    notes = List.copyOf(next);
  }

  public synchronized List<String> notes() {
    return notes;
  }
}
