package pl.softai.eslar.ingestion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.sun.net.httpserver.HttpServer;

import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.common.SdkPresence;

class LiveReadTest {
  private HttpServer server;
  private String base;
  private final AtomicReference<String> lastPath = new AtomicReference<>();

  @BeforeEach
  void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      lastPath.set(exchange.getRequestURI().getPath());
      byte[] body = responseFor(exchange.getRequestURI().getPath()).getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().add("Content-Type", "application/json");
      exchange.sendResponseHeaders(200, body.length);
      try (OutputStream out = exchange.getResponseBody()) {
        out.write(body);
      }
    });
    server.start();
    base = "http://127.0.0.1:" + server.getAddress().getPort();
  }

  @AfterEach
  void stop() {
    server.stop(0);
  }

  @ParameterizedTest
  @MethodSource("pulls")
  void pullCallsTheOfficialPathAndMapsTheEvent(String name, String path, String expected) {
    LiveRead live = new LiveRead();
    LinkTarget target = new LinkTarget(base, "tok", "", "app", "demo", "disk");
    CanonicalEvent event = live.pull(name, target, "1");
    assertEquals(name, event.source());
    assertEquals(expected, new String(event.body(), StandardCharsets.UTF_8));
    assertEquals(path, lastPath.get());
  }

  @Test
  void stdoutReadsTheLocalStream() throws Exception {
    Path file = Files.createTempFile("eslar-stdout", ".log");
    Files.writeString(file, "disk full");
    LiveRead live = new LiveRead();
    CanonicalEvent event = live.pull("stdout", LinkTarget.http(file.toUri().toString(), ""), "");
    assertEquals("disk full", new String(event.body(), StandardCharsets.UTF_8));
  }

  @Test
  void syslogReceivesOneDatagram() throws Exception {
    String line = "<165>1 2026-12-17T12:00:00.000Z host app 1 ID1 - disk full";
    int port;
    try (DatagramSocket probe = new DatagramSocket()) {
      port = probe.getLocalPort();
    }
    Thread sender = new Thread(() -> {
      try {
        Thread.sleep(200);
        try (DatagramSocket out = new DatagramSocket()) {
          byte[] body = line.getBytes(StandardCharsets.UTF_8);
          out.send(new DatagramPacket(body, body.length, new InetSocketAddress("127.0.0.1", port)));
        }
      } catch (Exception ignored) {
        // the assertion below fails if the datagram never arrives
      }
    });
    sender.start();
    LiveRead live = new LiveRead();
    CanonicalEvent event = live.pull("syslog", LinkTarget.http("udp://127.0.0.1:" + port, ""), "");
    assertEquals("disk full", new String(event.body(), StandardCharsets.UTF_8));
    sender.join(3000);
  }

  @Test
  void officialSdksAreOnTheClasspath() {
    SdkPresence.require("io.opentelemetry.proto.logs.v1.LogsData");
    SdkPresence.require("com.datadog.api.client.v2.api.LogsApi");
    SdkPresence.require("co.elastic.clients.elasticsearch.ElasticsearchClient");
    SdkPresence.require("org.opensearch.client.opensearch.OpenSearchClient");
    SdkPresence.require("software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient");
    SdkPresence.require("com.google.cloud.logging.Logging");
    SdkPresence.require("com.azure.monitor.query.LogsQueryClient");
    SdkPresence.require("io.sentry.Sentry");
    SdkPresence.require("com.splunk.logging.HttpEventCollectorSender");
  }

  static Stream<Arguments> pulls() {
    return Stream.of(
        Arguments.of("otlp", "/v1/logs", "disk full"),
        Arguments.of("loki", "/loki/api/v1/query_range", "disk full"),
        Arguments.of("tempo", "/api/traces/1", "checkout"),
        Arguments.of("prometheus", "/api/v1/query", "1"),
        Arguments.of("datadog", "/api/v2/logs/events/search", "disk full"),
        Arguments.of("dynatrace", "/platform/storage/query/v1/query:execute", "disk full"),
        Arguments.of("splunk", "/services/search/jobs/export", "disk full"),
        Arguments.of("elasticsearch", "/demo/_search", "disk full"),
        Arguments.of("opensearch", "/demo/_search", "disk full"),
        Arguments.of("elk", "/demo/_search", "disk full"),
        Arguments.of("sentry", "/api/0/organizations/demo/issues/", "ESLAR-1"),
        Arguments.of("cloudwatch", "/", "disk full"),
        Arguments.of("gcp-logging", "/v2/entries:list", "disk full"),
        Arguments.of("azure-monitor", "/v1/workspaces/demo/query", "disk full"),
        Arguments.of("journald", "/entries", "disk full"),
        Arguments.of("grafana", "/api/alertmanager/grafana/api/v2/alerts", "disk full"));
  }

  private static String responseFor(String path) {
    if (path.equals("/v1/logs")) {
      return "{\"resourceLogs\":[{\"scopeLogs\":[{\"logRecords\":[{\"body\":{\"stringValue\":\"disk full\"}}]}]}]}";
    }
    if (path.equals("/loki/api/v1/query_range")) {
      return "{\"data\":{\"result\":[{\"values\":[[\"1700000000000000000\",\"disk full\"]]}]}}";
    }
    if (path.startsWith("/api/traces/")) {
      return "{\"resourceSpans\":[{\"scopeSpans\":[{\"spans\":[{\"name\":\"checkout\"}]}]}]}";
    }
    if (path.equals("/api/v1/query")) {
      return "{\"status\":\"success\",\"data\":{\"result\":[{\"value\":[1700000000,\"1\"]}]}}";
    }
    if (path.equals("/api/v2/logs/events/search")) {
      return "{\"data\":[{\"attributes\":{\"message\":\"disk full\"}}]}";
    }
    if (path.contains("query:execute")) {
      return "{\"result\":{\"records\":[{\"content\":\"disk full\"}]}}";
    }
    if (path.equals("/services/search/jobs/export")) {
      return "{\"results\":[{\"_raw\":\"disk full\"}]}";
    }
    if (path.endsWith("/_search")) {
      return "{\"hits\":{\"hits\":[{\"_source\":{\"message\":\"disk full\"}}]}}";
    }
    if (path.contains("/issues")) {
      return "[{\"shortId\":\"ESLAR-1\"}]";
    }
    if (path.equals("/")) {
      return "{\"events\":[{\"message\":\"disk full\"}]}";
    }
    if (path.equals("/v2/entries:list")) {
      return "{\"entries\":[{\"textPayload\":\"disk full\"}]}";
    }
    if (path.contains("/query")) {
      return "{\"tables\":[{\"rows\":[[\"disk full\"]]}]}";
    }
    if (path.equals("/entries")) {
      return "[{\"MESSAGE\":\"disk full\"}]";
    }
    if (path.contains("/alerts")) {
      return "[{\"annotations\":{\"summary\":\"disk full\"}}]";
    }
    return "{}";
  }
}
