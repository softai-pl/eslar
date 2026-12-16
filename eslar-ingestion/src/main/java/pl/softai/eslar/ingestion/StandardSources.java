package pl.softai.eslar.ingestion;

final class OtlpSource extends UnlinkedSource {
  OtlpSource() { super("otlp"); }
}

final class LokiSource extends UnlinkedSource {
  LokiSource() { super("loki"); }
}

final class TempoSource extends UnlinkedSource {
  TempoSource() { super("tempo"); }
}

final class PrometheusSource extends UnlinkedSource {
  PrometheusSource() { super("prometheus"); }
}

final class DatadogSource extends UnlinkedSource {
  DatadogSource() { super("datadog"); }
}

final class DynatraceSource extends UnlinkedSource {
  DynatraceSource() { super("dynatrace"); }
}

final class SplunkSource extends UnlinkedSource {
  SplunkSource() { super("splunk"); }
}

final class ElkSource extends UnlinkedSource {
  ElkSource() { super("elk"); }
}

final class SentrySource extends UnlinkedSource {
  SentrySource() { super("sentry"); }
}

final class CloudWatchSource extends UnlinkedSource {
  CloudWatchSource() { super("cloudwatch"); }
}

final class GcpLoggingSource extends UnlinkedSource {
  GcpLoggingSource() { super("gcp-logging"); }
}

final class AzureMonitorSource extends UnlinkedSource {
  AzureMonitorSource() { super("azure-monitor"); }
}

final class SyslogSource extends UnlinkedSource {
  SyslogSource() { super("syslog"); }
}

final class JournaldSource extends UnlinkedSource {
  JournaldSource() { super("journald"); }
}

final class StdoutSource extends UnlinkedSource {
  StdoutSource() { super("stdout"); }
}
