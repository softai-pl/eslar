package pl.softai.eslar.learn;

import pl.softai.eslar.ingestion.SourceCatalog;
import pl.softai.eslar.ingestion.TelemetrySource;

/** Adapter (GoF): catalogued telemetry signature is the built-in manual of that system. */
public final class CatalogManual implements ManualSource {
  private final String system;

  public CatalogManual(String system) {
    this.system = system;
  }

  @Override
  public Manual read() {
    SourceCatalog catalog = new SourceCatalog();
    SourceCatalog.registerStandard(catalog);
    TelemetrySource source = catalog.create(system);
    if (source == null) {
      return new Manual(system, "", java.util.List.of());
    }
    String text = source.name() + " " + source.signature().api() + " " + source.signature().sdk();
    return new Manual(system, text, java.util.List.of(system.toLowerCase()));
  }
}
