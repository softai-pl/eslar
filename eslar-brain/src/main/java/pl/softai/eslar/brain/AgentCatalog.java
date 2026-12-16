package pl.softai.eslar.brain;

import java.util.ArrayList;
import java.util.List;

public final class AgentCatalog {
  @FunctionalInterface
  public interface Factory {
    Agent create();
  }

  private final List<Factory> factories = new ArrayList<>();

  public void add(Factory factory) {
    factories.add(factory);
  }

  public List<Agent> all() {
    List<Agent> agents = new ArrayList<>();
    for (Factory factory : factories) {
      agents.add(factory.create());
    }
    return agents;
  }

  public static void registerStandard(AgentCatalog catalog) {
    catalog.add(Architect::new);
    catalog.add(Developer::new);
    catalog.add(SecOpsAuditor::new);
    catalog.add(CodeReviewer::new);
  }
}
