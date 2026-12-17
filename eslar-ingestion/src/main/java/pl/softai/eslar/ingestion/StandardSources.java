package pl.softai.eslar.ingestion;

final class OtlpSource extends ConformingSource {
  OtlpSource() {
    super("otlp");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text(
        "resourceLogs", 0, "scopeLogs", 0, "logRecords", 0, "body", "stringValue"));
  }
}

final class LokiSource extends ConformingSource {
  LokiSource() {
    super("loki");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("data", "result", 0, "values", 0, 1));
  }
}

final class TempoSource extends ConformingSource {
  TempoSource() {
    super("tempo");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("resourceSpans", 0, "scopeSpans", 0, "spans", 0, "name"));
  }
}

final class PrometheusSource extends ConformingSource {
  PrometheusSource() {
    super("prometheus");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("data", "result", 0, "value", 1));
  }
}

final class DatadogSource extends ConformingSource {
  DatadogSource() {
    super("datadog");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("data", 0, "attributes", "message"));
  }
}

final class DynatraceSource extends ConformingSource {
  DynatraceSource() {
    super("dynatrace");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("result", "records", 0, "content"));
  }
}

final class SplunkSource extends ConformingSource {
  SplunkSource() {
    super("splunk");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("results", 0, "_raw"));
  }
}

final class ElasticsearchSource extends ConformingSource {
  ElasticsearchSource() {
    super("elasticsearch");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(SearchHit.message(raw));
  }
}

final class OpenSearchSource extends ConformingSource {
  OpenSearchSource() {
    super("opensearch");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(SearchHit.message(raw));
  }
}

final class SentrySource extends ConformingSource {
  SentrySource() {
    super("sentry");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("shortId"));
  }
}

final class CloudWatchSource extends ConformingSource {
  CloudWatchSource() {
    super("cloudwatch");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("events", 0, "message"));
  }
}

final class GcpLoggingSource extends ConformingSource {
  GcpLoggingSource() {
    super("gcp-logging");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("entries", 0, "textPayload"));
  }
}

final class AzureMonitorSource extends ConformingSource {
  AzureMonitorSource() {
    super("azure-monitor");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("tables", 0, "rows", 0, 0));
  }
}

final class SyslogSource extends ConformingSource {
  SyslogSource() {
    super("syslog");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return SyslogRecord.message(raw);
  }
}

final class JournaldSource extends ConformingSource {
  JournaldSource() {
    super("journald");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("MESSAGE"));
  }
}

final class StdoutSource extends ConformingSource {
  StdoutSource() {
    super("stdout");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    if (raw == null || raw.length == 0) {
      return null;
    }
    return raw.clone();
  }
}

final class GrafanaSource extends ConformingSource {
  GrafanaSource() {
    super("grafana");
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text(0, "annotations", "summary"));
  }
}
