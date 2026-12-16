package pl.softai.eslar.brain;

import java.util.ArrayList;
import java.util.List;
import pl.softai.eslar.common.CanonicalEvent;

public final class Consensus {
  public List<String> review(List<Agent> agents, CanonicalEvent event) {
    List<String> notes = new ArrayList<>();
    for (Agent agent : agents) {
      notes.add(agent.role() + ": " + agent.note(event));
    }
    return notes;
  }
}
