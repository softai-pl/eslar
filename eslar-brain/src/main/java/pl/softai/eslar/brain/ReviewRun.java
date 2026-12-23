package pl.softai.eslar.brain;

import java.util.List;
import pl.softai.eslar.common.CanonicalEvent;

/** Command (GoF): event -> remote score -> Consensus notes. */
public final class ReviewRun {
  public List<String> execute(EventSource events, NeuroSession neuro) {
    if (events == null || neuro == null) {
      throw new IllegalArgumentException("event source and neuro session are required");
    }
    CanonicalEvent event = events.read();
    AgentCatalog catalog = new AgentCatalog();
    AgentCatalog.registerStandard(catalog);
    try (GrpcNeuroScorer scorer = new GrpcNeuroScorer(neuro.target())) {
      return BrainRuntime.consensus(scorer).review(catalog.all(), event);
    }
  }
}
