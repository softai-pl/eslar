package pl.softai.eslar.brain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ReviewSinkTest {
  private HttpServer server;
  private String base;
  private final AtomicReference<String> lastMethod = new AtomicReference<>();
  private final AtomicReference<String> lastBody = new AtomicReference<>();

  @BeforeEach
  void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      lastMethod.set(exchange.getRequestMethod());
      lastBody.set(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
      byte[] body = "{\"key\":\"ES-1\"}".getBytes(StandardCharsets.UTF_8);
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

  @Test
  void withoutItsmUrlTheNotesStayPrinted() {
    List<String> notes = List.of("score: 0.81", "architect: stdout");
    assertEquals(notes, ReviewSinks.open(Map.of()).publish(notes));
  }

  @Test
  void itsmUrlPushesTheNotesAndPrintsTheMarker() {
    List<String> notes = List.of("score: 0.81", "architect: compact");
    List<String> published = ReviewSinks.open(Map.of(
            "itsm", "jira",
            "itsm-url", base,
            "token", "tok"))
        .publish(notes);
    assertEquals("POST", lastMethod.get());
    assertTrue(lastBody.get().contains("score: 0.81"));
    assertEquals("itsm: ES-1", published.get(published.size() - 1));
  }

  @Test
  void itsmUrlWithoutAdapterNameIsRejected() {
    assertThrows(IllegalArgumentException.class, () -> ReviewSinks.open(Map.of("itsm-url", base)));
  }
}
