package pl.softai.eslar.gateway;

import static org.junit.jupiter.api.Assertions.assertTrue;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.softai.eslar.brain.AttachedNeuro;
import pl.softai.eslar.proto.NeuroScoreGrpc;
import pl.softai.eslar.proto.ScoreReply;
import pl.softai.eslar.proto.ScoreRequest;

class AlignConsoleTest {
  @TempDir Path workspace;

  @Test
  void adminAlignsLogsWithDocsAndRecordsAnOperatorLesson() throws Exception {
    Path docs = workspace.resolve("manual.md");
    Path log = workspace.resolve("node.log");
    Path lessons = workspace.resolve("lessons.tsv");
    Path ledger = workspace.resolve("learn.sqlite");
    Files.writeString(docs, "`querier` answers reads. `ingester` writes chunks.\n", StandardCharsets.UTF_8);
    Files.writeString(log, "querier ready\ncompactor disk full error\n", StandardCharsets.UTF_8);
    Server neuro = ServerBuilder.forPort(0)
        .addService(new NeuroScoreGrpc.NeuroScoreImplBase() {
          @Override
          public void score(ScoreRequest request, StreamObserver<ScoreReply> observer) {
            observer.onNext(ScoreReply.newBuilder().setScore(0.5f).build());
            observer.onCompleted();
          }
        })
        .build()
        .start();
    Map<String, String> flags = new LinkedHashMap<>();
    flags.put("neuro", "127.0.0.1:" + neuro.getPort());
    flags.put("learn-db", ledger.toString());
    try (AttachedNeuro session = new AttachedNeuro("127.0.0.1:" + neuro.getPort());
        ConsoleServer console = new ConsoleServer("127.0.0.1:0", flags, session)) {
      HttpClient client = HttpClient.newHttpClient();
      String base = "http://127.0.0.1:" + console.port();
      String page = client.send(HttpRequest.newBuilder(URI.create(base + "/admin")).GET().build(),
          HttpResponse.BodyHandlers.ofString()).body();
      assertTrue(page.contains("Porównaj z dokumentacją"));
      assertTrue(page.contains("Baza lekcji"));
      assertTrue(page.contains("Zapisane lekcje"));
      String catalog = client.send(HttpRequest.newBuilder(URI.create(base + "/api/catalog")).GET().build(),
          HttpResponse.BodyHandlers.ofString()).body();
      assertTrue(catalog.contains("janusz"));
      String body = "system=loki&docs=" + docs + "&log=" + log + "&itsm=redmine";
      String aligned = client.send(
          HttpRequest.newBuilder(URI.create(base + "/api/align"))
              .header("Content-Type", "application/x-www-form-urlencoded")
              .POST(HttpRequest.BodyPublishers.ofString(body))
              .build(),
          HttpResponse.BodyHandlers.ofString()).body();
      assertTrue(aligned.contains("silent-component ingester"), aligned);
      assertTrue(aligned.contains("undocumented-log compactor"), aligned);
      assertTrue(aligned.contains("architect: ingester"), aligned);
      assertTrue(aligned.contains("developer: compactor"), aligned);
      String taught = client.send(
          HttpRequest.newBuilder(URI.create(base + "/api/teach"))
              .header("Content-Type", "application/x-www-form-urlencoded")
              .POST(HttpRequest.BodyPublishers.ofString(
                  body + "&teacher=operator&note=compactor+writes+chunks&label=0.2&teach-out=" + lessons
                      + "&learn-db=" + ledger))
              .build(),
          HttpResponse.BodyHandlers.ofString()).body();
      assertTrue(taught.contains("lesson: operator"), taught);
      assertTrue(Files.readString(lessons).contains("compactor"));
      String stored = client.send(HttpRequest.newBuilder(URI.create(base + "/api/lessons")).GET().build(),
          HttpResponse.BodyHandlers.ofString()).body();
      assertTrue(stored.contains("operator") && stored.contains("compactor"), stored);
    } finally {
      neuro.shutdownNow();
    }
  }
}
