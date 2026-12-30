package pl.softai.eslar.connectors;

import java.util.ArrayList;
import java.util.List;

public final class AdapterCatalog {
  @FunctionalInterface
  public interface Factory {
    ItsmAdapter create();
  }

  private final List<Factory> factories = new ArrayList<>();

  public void add(Factory factory) {
    factories.add(factory);
  }

  public java.util.List<String> names() {
    java.util.List<String> names = new java.util.ArrayList<>();
    for (Factory factory : factories) {
      names.add(factory.create().name());
    }
    return names;
  }

  public ItsmAdapter create(String name) {
    for (Factory factory : factories) {
      ItsmAdapter adapter = factory.create();
      if (adapter.name().equals(name)) {
        return adapter;
      }
    }
    return null;
  }

  public static void registerStandard(AdapterCatalog catalog) {
    catalog.add(LoopbackAdapter::new);
    catalog.add(JiraAdapter::new);
    catalog.add(ConfluenceAdapter::new);
    catalog.add(ServiceNowAdapter::new);
    catalog.add(RedmineAdapter::new);
    catalog.add(ManageEngineAdapter::new);
    catalog.add(GitHubAdapter::new);
    catalog.add(GitLabAdapter::new);
    catalog.add(BitbucketAdapter::new);
  }
}
