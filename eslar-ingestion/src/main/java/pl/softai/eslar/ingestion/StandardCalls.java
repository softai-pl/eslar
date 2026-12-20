package pl.softai.eslar.ingestion;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

import pl.softai.eslar.common.AuthHeaders;
import pl.softai.eslar.common.ExchangeRequest;
import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.common.VendorCall;

final class StandardCalls {
  private StandardCalls() {}

  static VendorCall[] all() {
    return new VendorCall[] {
        new OtlpCall(),
        new LokiCall(),
        new TempoCall(),
        new PrometheusCall(),
        new DatadogCall(),
        new DynatraceCall(),
        new SplunkCall(),
        new SearchCall("elasticsearch"),
        new SearchCall("opensearch"),
        new SearchCall("elk"),
        new SentryCall(),
        new CloudWatchCall(),
        new GcpLoggingCall(),
        new AzureMonitorCall(),
        new SyslogCall(),
        new JournaldCall(),
        new StdoutCall(),
        new GrafanaCall()
    };
  }

  private static String enc(String value) {
    return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
  }

  private static String q(LinkTarget target, String fallback) {
    return target.query().isBlank() ? fallback : target.query();
  }

  static final class OtlpCall implements VendorCall {
    @Override
    public String name() {
      return "otlp";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return ExchangeRequest.post(target.root() + "/v1/logs", AuthHeaders.bearerOrBasic(target),
          key == null || key.isBlank() ? "{}" : key);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(target.root() + "/v1/logs", AuthHeaders.bearerOrBasic(target), document);
    }
  }

  static final class LokiCall implements VendorCall {
    @Override
    public String name() {
      return "loki";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      String query = q(target, key == null || key.isBlank() ? "{job=\"eslar\"}" : key);
      return ExchangeRequest.get(
          target.root() + "/loki/api/v1/query_range?query=" + enc(query),
          AuthHeaders.bearerOrBasic(target));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(target.root() + "/loki/api/v1/push", AuthHeaders.bearerOrBasic(target), document);
    }
  }

  static final class TempoCall implements VendorCall {
    @Override
    public String name() {
      return "tempo";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      if (key != null && !key.isBlank()) {
        return ExchangeRequest.get(target.root() + "/api/traces/" + enc(key), AuthHeaders.bearerOrBasic(target));
      }
      return ExchangeRequest.get(
          target.root() + "/api/search?q=" + enc(q(target, "{}")),
          AuthHeaders.bearerOrBasic(target));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(target.root() + "/v1/traces", AuthHeaders.bearerOrBasic(target), document);
    }
  }

  static final class PrometheusCall implements VendorCall {
    @Override
    public String name() {
      return "prometheus";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      String query = q(target, key == null || key.isBlank() ? "up" : key);
      return ExchangeRequest.get(
          target.root() + "/api/v1/query?query=" + enc(query),
          AuthHeaders.bearerOrBasic(target));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      throw new UnsupportedOperationException("prometheus pull is the query API; remote write is not linked");
    }
  }

  static final class DatadogCall implements VendorCall {
    @Override
    public String name() {
      return "datadog";
    }

    private Map<String, String> headers(LinkTarget target) {
      Map<String, String> headers = new LinkedHashMap<>();
      headers.put("Accept", "application/json");
      if (!target.token().isBlank()) {
        headers.put("DD-API-KEY", target.token());
      }
      if (!target.secret().isBlank()) {
        headers.put("DD-APPLICATION-KEY", target.secret());
      }
      return headers;
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      String body = "{\"filter\":{\"query\":\"" + q(target, key == null ? "*" : key).replace("\"", "") + "\"}}";
      return ExchangeRequest.post(target.root() + "/api/v2/logs/events/search", headers(target), body);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(target.root() + "/api/v2/logs", headers(target), document);
    }
  }

  static final class DynatraceCall implements VendorCall {
    @Override
    public String name() {
      return "dynatrace";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      String body = "{\"query\":\"" + q(target, key == null || key.isBlank() ? "fetch logs" : key).replace("\"", "") + "\"}";
      return ExchangeRequest.post(
          target.root() + "/platform/storage/query/v1/query:execute",
          AuthHeaders.prefixed(target, "Api-Token "),
          body);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/api/v2/logs/ingest",
          AuthHeaders.prefixed(target, "Api-Token "),
          document);
    }
  }

  static final class SplunkCall implements VendorCall {
    @Override
    public String name() {
      return "splunk";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      String search = q(target, key == null || key.isBlank() ? "search index=main" : key);
      return ExchangeRequest.get(
          target.root() + "/services/search/jobs/export?output_mode=json&search=" + enc(search),
          AuthHeaders.prefixed(target, "Splunk "));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/services/collector",
          AuthHeaders.prefixed(target, "Splunk "),
          document);
    }
  }

  static final class SearchCall implements VendorCall {
    private final String name;

    SearchCall(String name) {
      this.name = name;
    }

    @Override
    public String name() {
      return name;
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      String index = target.scope().isBlank() ? "_all" : target.scope();
      String body = key == null || key.isBlank()
          ? "{\"query\":{\"match_all\":{}},\"size\":1}"
          : key;
      return ExchangeRequest.post(
          target.root() + "/" + index + "/_search",
          AuthHeaders.bearerOrBasic(target),
          body);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      String index = target.scope().isBlank() ? "eslar" : target.scope();
      return ExchangeRequest.post(
          target.root() + "/" + index + "/_doc",
          AuthHeaders.bearerOrBasic(target),
          document);
    }
  }

  static final class SentryCall implements VendorCall {
    @Override
    public String name() {
      return "sentry";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return ExchangeRequest.get(
          target.root() + "/api/0/organizations/" + enc(target.requireScope()) + "/issues/",
          AuthHeaders.bearerOrBasic(target));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      throw new UnsupportedOperationException("sentry read uses the HTTP API; event send uses the DSN SDK");
    }
  }

  static final class CloudWatchCall implements VendorCall {
    @Override
    public String name() {
      return "cloudwatch";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      String group = target.scope().isBlank() ? key : target.scope();
      String body = "{\"logGroupName\":\"" + (group == null ? "" : group.replace("\"", "")) + "\"}";
      return ExchangeRequest.post(
          target.root() + "/?Action=FilterLogEvents",
          AuthHeaders.bearerOrBasic(target),
          body);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/?Action=PutLogEvents",
          AuthHeaders.bearerOrBasic(target),
          document);
    }
  }

  static final class GcpLoggingCall implements VendorCall {
    @Override
    public String name() {
      return "gcp-logging";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      String body = "{\"resourceNames\":[\"projects/" + target.requireScope() + "\"],\"pageSize\":1}";
      return ExchangeRequest.post(
          target.root() + "/v2/entries:list",
          AuthHeaders.bearerOrBasic(target),
          body);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/v2/entries:write",
          AuthHeaders.bearerOrBasic(target),
          document);
    }
  }

  static final class AzureMonitorCall implements VendorCall {
    @Override
    public String name() {
      return "azure-monitor";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      String body = "{\"query\":\"" + q(target, key == null || key.isBlank() ? "Heartbeat | take 1" : key).replace("\"", "") + "\"}";
      return ExchangeRequest.post(
          target.root() + "/v1/workspaces/" + enc(target.requireScope()) + "/query",
          AuthHeaders.bearerOrBasic(target),
          body);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      throw new UnsupportedOperationException("azure monitor query is read-only; ingestion uses the logs SDK");
    }
  }

  static final class SyslogCall implements VendorCall {
    @Override
    public String name() {
      return "syslog";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return new ExchangeRequest("RECV", target.root(), Map.of(), new byte[0]);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      byte[] body = document == null ? new byte[0] : document.getBytes(StandardCharsets.UTF_8);
      return new ExchangeRequest("SEND", target.root(), Map.of(), body);
    }
  }

  static final class JournaldCall implements VendorCall {
    @Override
    public String name() {
      return "journald";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      Map<String, String> headers = AuthHeaders.bearerOrBasic(target);
      headers.put("Accept", "application/json");
      return ExchangeRequest.get(target.root() + "/entries", headers);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      throw new UnsupportedOperationException("journald gateway is read-only");
    }
  }

  static final class StdoutCall implements VendorCall {
    @Override
    public String name() {
      return "stdout";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return new ExchangeRequest("READ", target.root(), Map.of(), new byte[0]);
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      byte[] body = document == null ? new byte[0] : document.getBytes(StandardCharsets.UTF_8);
      return new ExchangeRequest("WRITE", target.root(), Map.of(), body);
    }
  }

  static final class GrafanaCall implements VendorCall {
    @Override
    public String name() {
      return "grafana";
    }

    @Override
    public ExchangeRequest pull(LinkTarget target, String key) {
      return ExchangeRequest.get(
          target.root() + "/api/alertmanager/grafana/api/v2/alerts",
          AuthHeaders.bearerOrBasic(target));
    }

    @Override
    public ExchangeRequest push(LinkTarget target, String key, String document) {
      return ExchangeRequest.post(
          target.root() + "/api/annotations",
          AuthHeaders.bearerOrBasic(target),
          document);
    }
  }
}
