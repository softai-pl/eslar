package pl.softai.eslar.ingestion;

import pl.softai.eslar.common.VendorSignature;

final class OtlpSource extends ConformingSource {
  OtlpSource() {
    super("otlp", new VendorSignature(
        "OTLP/JSON resourceLogs logRecords body.stringValue https://opentelemetry.io/docs/specs/otlp/",
        "io.opentelemetry.proto:opentelemetry-proto"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text(
        "resourceLogs", 0, "scopeLogs", 0, "logRecords", 0, "body", "stringValue"));
  }
}

final class LokiSource extends ConformingSource {
  LokiSource() {
    super("loki", VendorSignature.http(
        "GET /loki/api/v1/query_range https://grafana.com/docs/loki/latest/reference/loki-http-api/"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("data", "result", 0, "values", 0, 1));
  }
}

final class TempoSource extends ConformingSource {
  TempoSource() {
    super("tempo", VendorSignature.http(
        "OTLP/JSON resourceSpans spans name https://grafana.com/docs/tempo/latest/api_docs/"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("resourceSpans", 0, "scopeSpans", 0, "spans", 0, "name"));
  }
}

final class PrometheusSource extends ConformingSource {
  PrometheusSource() {
    super("prometheus", VendorSignature.http(
        "GET /api/v1/query https://prometheus.io/docs/prometheus/latest/querying/api/"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("data", "result", 0, "value", 1));
  }
}

final class DatadogSource extends ConformingSource {
  DatadogSource() {
    super("datadog", new VendorSignature(
        "logs search data attributes.message https://docs.datadoghq.com/api/latest/logs/",
        "com.datadoghq:datadog-api-client"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("data", 0, "attributes", "message"));
  }
}

final class DynatraceSource extends ConformingSource {
  DynatraceSource() {
    super("dynatrace", VendorSignature.http(
        "Grail DQL result.records content https://docs.dynatrace.com/docs/dynatrace-api/environment-api/log-monitoring-v2/post-ingest-logs"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("result", "records", 0, "content"));
  }
}

final class SplunkSource extends ConformingSource {
  SplunkSource() {
    super("splunk", new VendorSignature(
        "GET /services/search/jobs results _raw",
        "com.splunk.logging:splunk-library-javalogging (HEC send); search has no official Java SDK"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("results", 0, "_raw"));
  }
}

final class ElasticsearchSource extends ConformingSource {
  ElasticsearchSource() {
    super("elasticsearch", new VendorSignature(
        "search hits.hits _source.message https://www.elastic.co/docs/reference/elasticsearch/clients/java/setup/installation",
        "co.elastic.clients:elasticsearch-java"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(SearchHit.message(raw));
  }
}

final class OpenSearchSource extends ConformingSource {
  OpenSearchSource() {
    super("opensearch", new VendorSignature(
        "search hits.hits _source.message https://docs.opensearch.org/latest/clients/java/",
        "org.opensearch.client:opensearch-java"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(SearchHit.message(raw));
  }
}

final class SentrySource extends ConformingSource {
  SentrySource() {
    super("sentry", new VendorSignature(
        "GET /api/0/organizations/{org}/issues/ shortId https://docs.sentry.io/api/events/list-an-organizations-issues/",
        "io.sentry:sentry (send); read is the HTTP API"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("shortId"));
  }
}

final class CloudWatchSource extends ConformingSource {
  CloudWatchSource() {
    super("cloudwatch", new VendorSignature(
        "FilterLogEvents events message https://docs.aws.amazon.com/sdk-for-java/latest/developer-guide/java_cloudwatch-logs_code_examples.html",
        "software.amazon.awssdk:cloudwatchlogs"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("events", 0, "message"));
  }
}

final class GcpLoggingSource extends ConformingSource {
  GcpLoggingSource() {
    super("gcp-logging", new VendorSignature(
        "entries.list textPayload https://cloud.google.com/logging/docs/reference/libraries",
        "com.google.cloud:google-cloud-logging"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("entries", 0, "textPayload"));
  }
}

final class AzureMonitorSource extends ConformingSource {
  AzureMonitorSource() {
    super("azure-monitor", new VendorSignature(
        "LogsQueryClient tables rows https://learn.microsoft.com/en-us/java/api/com.azure.monitor.query.logsqueryclient",
        "com.azure:azure-monitor-query"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("tables", 0, "rows", 0, 0));
  }
}

final class SyslogSource extends ConformingSource {
  SyslogSource() {
    super("syslog", VendorSignature.http(
        "RFC 5424 MSG https://www.rfc-editor.org/rfc/rfc5424.html"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return SyslogRecord.message(raw);
  }
}

final class JournaldSource extends ConformingSource {
  JournaldSource() {
    super("journald", VendorSignature.http(
        "GET /entries MESSAGE https://www.freedesktop.org/software/systemd/man/latest/systemd-journal-gatewayd.service.html"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text("MESSAGE"));
  }
}

final class StdoutSource extends ConformingSource {
  StdoutSource() {
    super("stdout", VendorSignature.http("process byte stream"));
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
    super("grafana", VendorSignature.http(
        "GET /api/alertmanager/grafana/api/v2/alerts annotations.summary https://grafana.com/docs/grafana/latest/developer-resources/api-reference/http-api/"));
  }

  @Override
  protected byte[] recordOf(byte[] raw) {
    return bytes(JsonText.parse(raw).text(0, "annotations", "summary"));
  }
}
