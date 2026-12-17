package pl.softai.eslar.ingestion;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.common.VendorSignature;

class SourceCatalogTest {
  @Test
  void loopbackReturnsTheSameBytes() {
    SourceCatalog catalog = new SourceCatalog();
    SourceCatalog.registerStandard(catalog);
    byte[] raw = {4, 5, 6};
    TelemetrySource source = catalog.create("loopback");
    assertNotNull(source);
    assertArrayEquals(raw, source.read(raw).body());
    assertEquals("loopback", source.read(raw).source());
  }

  @ParameterizedTest
  @MethodSource("documents")
  void recordedDocumentBecomesTheEvent(String name, String document, String expected) {
    SourceCatalog catalog = new SourceCatalog();
    SourceCatalog.registerStandard(catalog);
    TelemetrySource source = catalog.create(name);
    assertNotNull(source);
    CanonicalEvent event = source.read(document.getBytes(StandardCharsets.UTF_8));
    assertEquals(name, event.source());
    assertEquals(expected, new String(event.body(), StandardCharsets.UTF_8));
  }

  @ParameterizedTest
  @MethodSource("names")
  void documentWithoutTheRecordIsRefused(String name) {
    SourceCatalog catalog = new SourceCatalog();
    SourceCatalog.registerStandard(catalog);
    TelemetrySource source = catalog.create(name);
    IllegalArgumentException error = assertThrows(
        IllegalArgumentException.class, () -> source.read("{}".getBytes(StandardCharsets.UTF_8)));
    assertEquals(name + " record does not match the canonical contract", error.getMessage());
  }

  @Test
  void stdoutReturnsTheStreamAndRejectsEmpty() {
    SourceCatalog catalog = new SourceCatalog();
    SourceCatalog.registerStandard(catalog);
    TelemetrySource stdout = catalog.create("stdout");
    byte[] raw = "disk full".getBytes(StandardCharsets.UTF_8);
    assertArrayEquals(raw, stdout.read(raw).body());
    assertThrows(IllegalArgumentException.class, () -> stdout.read(new byte[0]));
  }

  @Test
  void foreignLogRegistersOutsideTheStandardList() throws Exception {
    SourceCatalog catalog = new SourceCatalog();
    catalog.add(SampleForeignLog::new);
    TelemetrySource source = catalog.create("sample-foreign");
    byte[] raw = "disk full".getBytes(StandardCharsets.UTF_8);
    CanonicalEvent event = source.read(raw);
    assertEquals("sample-foreign", event.source());
    assertArrayEquals(raw, event.body());
    assertThrows(IllegalArgumentException.class, () -> new BrokenForeignLog().read(raw));
    SourceCatalog standard = new SourceCatalog();
    SourceCatalog.registerStandard(standard);
    assertEquals(null, standard.create("sample-foreign"));
    String listed = Files.readString(Path.of("src/main/java/pl/softai/eslar/ingestion/SourceCatalog.java"));
    assertFalse(listed.contains("sample-foreign"));
  }

  @ParameterizedTest
  @MethodSource("signedSystems")
  void systemIsSignedWithItsApiAndSdk(String name, String apiStart, String sdk) {
    SourceCatalog catalog = new SourceCatalog();
    SourceCatalog.registerStandard(catalog);
    VendorSignature signature = catalog.create(name).signature();
    assertEquals(sdk, signature.sdk());
    assertEquals(true, signature.api().startsWith(apiStart));
  }

  static Stream<Arguments> signedSystems() {
    return Stream.of(
        Arguments.of("otlp", "OTLP/JSON", "io.opentelemetry.proto:opentelemetry-proto"),
        Arguments.of("loki", "GET /loki/api/v1/query_range", "no official Java SDK"),
        Arguments.of("tempo", "OTLP/JSON resourceSpans", "no official Java SDK"),
        Arguments.of("prometheus", "GET /api/v1/query", "no official Java SDK"),
        Arguments.of("datadog", "logs search", "com.datadoghq:datadog-api-client"),
        Arguments.of("dynatrace", "Grail DQL", "no official Java SDK"),
        Arguments.of("splunk", "GET /services/search/jobs",
            "com.splunk.logging:splunk-library-javalogging (HEC send); search has no official Java SDK"),
        Arguments.of("elasticsearch", "search hits.hits", "co.elastic.clients:elasticsearch-java"),
        Arguments.of("opensearch", "search hits.hits", "org.opensearch.client:opensearch-java"),
        Arguments.of("elk", "search hits.hits", "co.elastic.clients:elasticsearch-java"),
        Arguments.of("sentry", "GET /api/0/organizations/",
            "io.sentry:sentry (send); read is the HTTP API"),
        Arguments.of("cloudwatch", "FilterLogEvents", "software.amazon.awssdk:cloudwatchlogs"),
        Arguments.of("gcp-logging", "entries.list", "com.google.cloud:google-cloud-logging"),
        Arguments.of("azure-monitor", "LogsQueryClient", "com.azure:azure-monitor-query"),
        Arguments.of("syslog", "RFC 5424", "no official Java SDK"),
        Arguments.of("journald", "GET /entries", "no official Java SDK"),
        Arguments.of("stdout", "process byte stream", "no official Java SDK"),
        Arguments.of("grafana", "GET /api/alertmanager/grafana/api/v2/alerts", "no official Java SDK"));
  }

  static Stream<String> names() {
    return Stream.of(
        "otlp", "loki", "tempo", "prometheus", "datadog", "dynatrace", "splunk",
        "elasticsearch", "opensearch", "elk", "sentry", "cloudwatch", "gcp-logging",
        "azure-monitor", "syslog", "journald", "grafana");
  }

  static Stream<Arguments> documents() {
    String hit = "{\"hits\":{\"hits\":[{\"_source\":{\"message\":\"disk full\"}}]}}";
    return Stream.of(
        Arguments.of("otlp",
            "{\"resourceLogs\":[{\"scopeLogs\":[{\"logRecords\":[{\"body\":{\"stringValue\":\"disk full\"}}]}]}]}",
            "disk full"),
        Arguments.of("loki",
            "{\"data\":{\"result\":[{\"values\":[[\"1700000000000000000\",\"disk full\"]]}]}}",
            "disk full"),
        Arguments.of("tempo",
            "{\"resourceSpans\":[{\"scopeSpans\":[{\"spans\":[{\"name\":\"checkout\"}]}]}]}",
            "checkout"),
        Arguments.of("prometheus",
            "{\"status\":\"success\",\"data\":{\"result\":[{\"value\":[1700000000,\"1\"]}]}}",
            "1"),
        Arguments.of("datadog",
            "{\"data\":[{\"attributes\":{\"message\":\"disk full\"}}]}",
            "disk full"),
        Arguments.of("dynatrace",
            "{\"result\":{\"records\":[{\"content\":\"disk full\"}]}}",
            "disk full"),
        Arguments.of("splunk",
            "{\"results\":[{\"_raw\":\"disk full\"}]}",
            "disk full"),
        Arguments.of("elasticsearch", hit, "disk full"),
        Arguments.of("opensearch", hit, "disk full"),
        Arguments.of("elk", hit, "disk full"),
        Arguments.of("sentry", "{\"shortId\":\"ESLAR-1\"}", "ESLAR-1"),
        Arguments.of("cloudwatch", "{\"events\":[{\"message\":\"disk full\"}]}", "disk full"),
        Arguments.of("gcp-logging", "{\"entries\":[{\"textPayload\":\"disk full\"}]}", "disk full"),
        Arguments.of("azure-monitor", "{\"tables\":[{\"rows\":[[\"disk full\"]]}]}", "disk full"),
        Arguments.of("syslog",
            "<165>1 2026-12-17T12:00:00.000Z host app 1 ID1 - disk full",
            "disk full"),
        Arguments.of("journald", "{\"MESSAGE\":\"disk full\"}", "disk full"),
        Arguments.of("grafana", "[{\"annotations\":{\"summary\":\"disk full\"}}]", "disk full"));
  }

  static final class SampleForeignLog extends ConformingSource {
    SampleForeignLog() {
      super("sample-foreign");
    }

    @Override
    protected byte[] recordOf(byte[] raw) {
      return raw == null || raw.length == 0 ? null : raw.clone();
    }
  }

  static final class BrokenForeignLog extends ConformingSource {
    BrokenForeignLog() {
      super("broken-foreign");
    }

    @Override
    protected byte[] recordOf(byte[] raw) {
      return null;
    }
  }
}
