package pl.softai.eslar.sandbox;

import java.util.ArrayList;
import java.util.List;

public final class CloudCatalog {
  @FunctionalInterface
  public interface Factory {
    CloudProfile create();
  }

  private final List<Factory> factories = new ArrayList<>();

  public void add(Factory factory) {
    factories.add(factory);
  }

  public CloudProfile create(String name) {
    for (Factory factory : factories) {
      CloudProfile profile = factory.create();
      if (profile.name().equals(name)) {
        return profile;
      }
    }
    return null;
  }

  public static void registerStandard(CloudCatalog catalog) {
    catalog.add(GcpProfile::new);
    catalog.add(AwsProfile::new);
    catalog.add(AzureProfile::new);
  }
}
