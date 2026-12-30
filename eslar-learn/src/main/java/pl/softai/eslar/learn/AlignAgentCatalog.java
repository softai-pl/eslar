package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;

/** Factory Method: role agents that read one documentation alignment. */
public final class AlignAgentCatalog {
  @FunctionalInterface
  public interface Factory {
    AlignAgent create();
  }

  private final List<Factory> factories = new ArrayList<>();

  public void add(Factory factory) {
    factories.add(factory);
  }

  public List<AlignAgent> all() {
    List<AlignAgent> agents = new ArrayList<>();
    for (Factory factory : factories) {
      agents.add(factory.create());
    }
    return agents;
  }

  public static void registerStandard(AlignAgentCatalog catalog) {
    catalog.add(ArchitectAlignAgent::new);
    catalog.add(DeveloperAlignAgent::new);
    catalog.add(SecopsAlignAgent::new);
    catalog.add(ReviewerAlignAgent::new);
  }
}
