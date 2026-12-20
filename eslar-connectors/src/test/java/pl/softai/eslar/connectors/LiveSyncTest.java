package pl.softai.eslar.connectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import com.sun.net.httpserver.HttpServer;

import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.common.SdkPresence;

class LiveSyncTest {
  private HttpServer server;
  private String base;
  private final AtomicReference<String> lastPath = new AtomicReference<>();
  private final AtomicReference<String> lastAuth = new AtomicReference<>();
  private final AtomicReference<String> lastMethod = new AtomicReference<>();

  @BeforeEach
  void start() throws IOException {
    server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext("/", exchange -> {
      lastPath.set(exchange.getRequestURI().getPath());
      lastMethod.set(exchange.getRequestMethod());
      String auth = exchange.getRequestHeaders().getFirst("Authorization");
      if (auth == null) {
        auth = exchange.getRequestHeaders().getFirst("X-Redmine-API-Key");
      }
      if (auth == null) {
        auth = exchange.getRequestHeaders().getFirst("PRIVATE-TOKEN");
      }
      lastAuth.set(auth);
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
  void pullCallsTheOfficialPathAndMapsTheMarker(String name, String key, String path, String marker) {
    LiveSync sync = new LiveSync();
    LinkTarget target = new LinkTarget(base, "tok", "", "", "acme/app", "");
    assertEquals(marker, sync.pull(name, target, key));
    assertEquals("GET", lastMethod.get());
    assertEquals(path, lastPath.get());
    assertTrue(lastAuth.get() != null && lastAuth.get().contains("tok"));
  }

  @ParameterizedTest
  @MethodSource("pulls")
  void pushCallsTheOfficialWritePath(String name, String key, String path, String marker) {
    LiveSync sync = new LiveSync();
    LinkTarget target = new LinkTarget(base, "tok", "", "", "acme/app", "");
    String document = responseFor(path);
    assertEquals(marker, sync.push(name, target, key, document));
    assertEquals("POST", lastMethod.get());
  }

  static Stream<Arguments> pulls() {
    return Stream.of(
        Arguments.of("jira", "ES-1", "/rest/api/3/issue/ES-1", "ES-1"),
        Arguments.of("confluence", "123", "/wiki/api/v2/pages/123", "123"),
        Arguments.of("servicenow", "sys1", "/api/now/table/incident/sys1", "INC0010001"),
        Arguments.of("redmine", "7", "/issues/7.json", "7"),
        Arguments.of("manageengine", "42", "/api/v3/requests/42", "42"),
        Arguments.of("github", "12", "/repos/acme/app/issues/12", "12"),
        Arguments.of("gitlab", "4", "/api/v4/projects/acme/app/issues/4", "4"),
        Arguments.of("bitbucket", "9", "/2.0/repositories/acme/app/pullrequests/9", "9"));
  }

  @org.junit.jupiter.api.Test
  void officialSdksAreOnTheClasspath() {
    SdkPresence.require("org.kohsuke.github.GitHub");
    SdkPresence.require("org.gitlab4j.api.GitLabApi");
  }

  private static String responseFor(String path) {
    if (path.contains("/rest/api/3/issue")) {
      return "{\"key\":\"ES-1\"}";
    }
    if (path.contains("/wiki/api/v2/pages")) {
      return "{\"id\":\"123\"}";
    }
    if (path.contains("/api/now/table/incident")) {
      return "{\"result\":{\"number\":\"INC0010001\"}}";
    }
    if (path.contains("/issues/") && path.endsWith(".json")) {
      return "{\"issue\":{\"id\":7}}";
    }
    if (path.contains("/issues.json")) {
      return "{\"issue\":{\"id\":7}}";
    }
    if (path.contains("/api/v3/requests")) {
      return "{\"request\":{\"id\":\"42\"}}";
    }
    if (path.contains("/repos/") && path.contains("/issues")) {
      return "{\"number\":12}";
    }
    if (path.contains("/api/v4/projects/")) {
      return "{\"iid\":4}";
    }
    if (path.contains("/pullrequests")) {
      return "{\"id\":9}";
    }
    return "{}";
  }
}
