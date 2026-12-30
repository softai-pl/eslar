package pl.softai.eslar.learn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AlignRunTest {
  @TempDir Path workspace;

  @Test
  void reportsSilentComponentsUndocumentedFaultsAndTicketDrafts() throws Exception {
    Path docs = workspace.resolve("manual.md");
    Path log = workspace.resolve("node.log");
    Files.writeString(
        docs,
        "Loki stores streams. `querier` answers reads. `ingester` writes chunks. Errors go to the operator.\n",
        StandardCharsets.UTF_8);
    Files.writeString(
        log,
        "querier ready\ncompactor[1:2] disk full error\n",
        StandardCharsets.UTF_8);
    AlignmentReport report = AlignMain.align(Map.of(
        "system", "loki",
        "docs", docs.toString(),
        "log", log.toString(),
        "itsm", "redmine"));
    String text = String.join("\n", report.lines());
    assertTrue(text.contains("finding: silent-component ingester"));
    assertTrue(text.contains("finding: undocumented-log compactor"));
    assertTrue(text.contains("ticket: redmine | ESLAR silent-component ingester"));
    assertTrue(!text.contains("undocumented-log ready"));
    assertTrue(report.score() >= 0f && report.score() <= 1f);
  }

  @Test
  void missingDocumentationBecomesAFinding() throws Exception {
    Path log = workspace.resolve("node.log");
    Files.writeString(log, "disk full error\n", StandardCharsets.UTF_8);
    AlignmentReport report = new AlignRun(new OverlapScorer()).execute(
        new MissingManual("billing"),
        new FileLogs("billing", log),
        "jira");
    assertEquals(0f, report.score());
    assertTrue(report.lines().stream().anyMatch(line -> line.contains("missing-docs billing")));
    assertTrue(report.lines().stream().anyMatch(line -> line.contains("ticket: jira")));
  }

  @Test
  void pushesDraftsWhenTheItsmUrlAnswers() throws Exception {
    Path docs = workspace.resolve("manual.md");
    Path log = workspace.resolve("node.log");
    Files.writeString(docs, "`ingester` writes chunks.\n", StandardCharsets.UTF_8);
    Files.writeString(log, "querier ready\n", StandardCharsets.UTF_8);
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      byte[] body = "{\"issue\":{\"id\":7}}".getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().add("Content-Type", "application/json");
      exchange.sendResponseHeaders(200, body.length);
      try (OutputStream out = exchange.getResponseBody()) {
        out.write(body);
      }
    });
    server.start();
    try {
      Map<String, String> flags = new HashMap<>();
      flags.put("system", "loki");
      flags.put("docs", docs.toString());
      flags.put("log", log.toString());
      flags.put("itsm", "redmine");
      flags.put("itsm-url", "http://127.0.0.1:" + server.getAddress().getPort());
      flags.put("token", "loopback");
      List<String> lines = AlignPublisher.publish(flags, AlignMain.align(flags));
      assertTrue(lines.stream().anyMatch(line -> line.equals("itsm: 7")));
    } finally {
      server.stop(0);
    }
  }

  @Test
  void catalogManualUsesTheTelemetrySignature() {
    Manual manual = new CatalogManual("loki").read();
    assertTrue(manual.text().contains("loki"));
    assertTrue(manual.components().contains("loki"));
  }
}
