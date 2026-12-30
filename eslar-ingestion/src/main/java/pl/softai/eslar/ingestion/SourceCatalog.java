package pl.softai.eslar.ingestion;

import java.util.ArrayList;
import java.util.List;

public final class SourceCatalog {
  @FunctionalInterface
  public interface Factory {
    TelemetrySource create();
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

  public TelemetrySource create(String name) {
    for (Factory factory : factories) {
      TelemetrySource source = factory.create();
      if (source.name().equals(name)) {
        return source;
      }
    }
    return null;
  }

  public static void registerStandard(SourceCatalog catalog) {
    catalog.add(LoopbackSource::new);
    catalog.add(OtlpSource::new);
    catalog.add(LokiSource::new);
    catalog.add(TempoSource::new);
    catalog.add(PrometheusSource::new);
    catalog.add(DatadogSource::new);
    catalog.add(DynatraceSource::new);
    catalog.add(SplunkSource::new);
    catalog.add(ElasticsearchSource::new);
    catalog.add(OpenSearchSource::new);
    catalog.add(() -> new RelaySource("elk", new ElasticsearchSource()));
    catalog.add(SentrySource::new);
    catalog.add(CloudWatchSource::new);
    catalog.add(GcpLoggingSource::new);
    catalog.add(AzureMonitorSource::new);
    catalog.add(SyslogSource::new);
    catalog.add(JournaldSource::new);
    catalog.add(StdoutSource::new);
    catalog.add(GrafanaSource::new);
  }
}
