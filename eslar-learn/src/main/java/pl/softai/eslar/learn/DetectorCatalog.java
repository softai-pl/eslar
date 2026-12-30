package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;

/** Factory Method catalog of gap detectors. */
public final class DetectorCatalog {
  @FunctionalInterface
  public interface Factory {
    GapDetector create();
  }

  private final List<Factory> factories = new ArrayList<>();

  public void add(Factory factory) {
    factories.add(factory);
  }

  public List<GapDetector> all() {
    List<GapDetector> detectors = new ArrayList<>();
    for (Factory factory : factories) {
      detectors.add(factory.create());
    }
    return detectors;
  }

  public static void registerStandard(DetectorCatalog catalog) {
    catalog.add(MissingManualDetector::new);
    catalog.add(SilentComponentDetector::new);
    catalog.add(UndocumentedLogDetector::new);
    catalog.add(FaultWithoutDocDetector::new);
  }
}
