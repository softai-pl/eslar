package pl.softai.eslar.gateway;

import java.util.ArrayList;
import java.util.List;

public final class RouteCatalog {
  @FunctionalInterface
  public interface Factory {
    Route create();
  }

  private final List<Factory> factories = new ArrayList<>();

  public void add(Factory factory) {
    factories.add(factory);
  }

  public Route find(String path) {
    for (Factory factory : factories) {
      Route route = factory.create();
      if (route.path().equals(path)) {
        return route;
      }
    }
    return null;
  }

  public static void registerStandard(RouteCatalog catalog) {
    catalog.add(WebhookRoute::new);
  }
}
