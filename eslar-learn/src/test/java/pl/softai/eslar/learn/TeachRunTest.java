package pl.softai.eslar.learn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TeachRunTest {
  @TempDir Path workspace;

  @Test
  void operatorNoteBecomesATrainingRow() throws Exception {
    Path docs = workspace.resolve("manual.md");
    Path log = workspace.resolve("node.log");
    Path store = workspace.resolve("lessons.tsv");
    Files.writeString(docs, "`querier` answers reads.\n", StandardCharsets.UTF_8);
    Files.writeString(log, "compactor disk full error\n", StandardCharsets.UTF_8);
    AlignmentReport report = AlignMain.align(Map.of(
        "system", "loki", "docs", docs.toString(), "log", log.toString()));
    List<String> lines = AlignMain.teach(Map.of(
        "system", "loki",
        "docs", docs.toString(),
        "log", log.toString(),
        "teacher", "operator",
        "note", "`compactor` is the disk writer and must be documented",
        "label", "0.2",
        "teach-out", store.toString()), report);
    assertTrue(lines.stream().anyMatch(line -> line.startsWith("lesson: operator")));
    String row = Files.readString(store, StandardCharsets.UTF_8);
    assertTrue(row.startsWith("0.2\t"));
    assertTrue(row.contains("compactor"));
  }

  @Test
  void januszTeacherReadsTheLocalOllamaReply() throws Exception {
    HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/api/chat", exchange -> {
      byte[] body = "{\"message\":{\"content\":\"label: 0.3\\nsupplement: `compactor` writes chunks\"}}"
          .getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().add("Content-Type", "application/json");
      exchange.sendResponseHeaders(200, body.length);
      try (OutputStream out = exchange.getResponseBody()) {
        out.write(body);
      }
    });
    server.start();
    try {
      Lesson lesson = new JanuszTeacher(
          "http://127.0.0.1:" + server.getAddress().getPort() + "/api/chat",
          "qwen2.5:7b")
          .teach(new TeachRequest("loki", "querier", "compactor error", List.of(), "disk writer", null));
      assertEquals("janusz", lesson.teacher());
      assertEquals(0.3f, lesson.label());
      assertTrue(lesson.supplement().contains("compactor"));
    } finally {
      server.stop(0);
    }
  }

  @Test
  void catalogRegistersLocalAndExternalTeachers() {
    TeacherCatalog catalog = new TeacherCatalog();
    TeacherCatalog.registerStandard(catalog);
    assertTrue(catalog.names().containsAll(List.of("operator", "janusz", "grok", "claude", "openai", "antigravity")));
    assertEquals("grok", catalog.open("grok", Map.of()).name());
    assertTrue(catalog.open("grok", Map.of()) instanceof UnlinkedTeacher);
    assertTrue(catalog.open("claude", Map.of("teacher-token", "tok")) instanceof ClaudeTeacher);
    assertTrue(catalog.open("antigravity", Map.of()) instanceof UnlinkedTeacher);
  }
}
