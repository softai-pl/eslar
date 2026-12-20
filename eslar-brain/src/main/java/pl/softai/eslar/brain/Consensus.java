package pl.softai.eslar.brain;

import java.util.ArrayList;
import java.util.List;
import pl.softai.eslar.common.CanonicalEvent;

public final class Consensus {
  private final EventScorer scorer;

  public Consensus(EventScorer scorer) {
    if (scorer == null) {
      throw new IllegalArgumentException("scorer is required");
    }
    this.scorer = scorer;
  }

  public List<String> review(List<Agent> agents, CanonicalEvent event) {
    List<String> notes = new ArrayList<>();
    notes.add("score: " + scorer.score(event));
    for (Agent agent : agents) {
      notes.add(agent.role() + ": " + agent.note(event));
    }
    return notes;
  }
}
