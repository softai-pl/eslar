package pl.softai.eslar.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.softai.eslar.brain.AttachedNeuro;
import pl.softai.eslar.proto.NeuroScoreGrpc;
import pl.softai.eslar.proto.ScoreReply;
import pl.softai.eslar.proto.ScoreRequest;

class ConsoleServerTest {
  @TempDir Path workspace;

  @Test
  void pageAndReviewUseTheRemoteHead() throws Exception {
    Path log = workspace.resolve("node.compact.log");
    Files.writeString(
        log,
        "2026-12-23 14:00:01.000 E kernel[1:2] disk full on volume\n",
        StandardCharsets.UTF_8);
    Server neuro = ServerBuilder.forPort(0)
        .addService(new NeuroScoreGrpc.NeuroScoreImplBase() {
          @Override
          public void score(ScoreRequest request, StreamObserver<ScoreReply> observer) {
            observer.onNext(ScoreReply.newBuilder().setScore(0.91f).build());
            observer.onCompleted();
          }
        })
        .build()
        .start();
    try (AttachedNeuro session = new AttachedNeuro("127.0.0.1:" + neuro.getPort());
        ConsoleServer console = new ConsoleServer(
            "127.0.0.1:0",
            Map.of("neuro", "127.0.0.1:" + neuro.getPort(), "log", log.toString()),
            session)) {
      HttpClient client = HttpClient.newHttpClient();
      HttpResponse<String> page = client.send(
          HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + console.port() + "/")).GET().build(),
          HttpResponse.BodyHandlers.ofString());
      assertEquals(200, page.statusCode());
      assertTrue(page.body().contains("Recenzuj zdarzenie"));
      HttpResponse<String> review = client.send(
          HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + console.port() + "/api/review"))
              .header("Content-Type", "application/x-www-form-urlencoded")
              .POST(HttpRequest.BodyPublishers.ofString("log=" + log))
              .build(),
          HttpResponse.BodyHandlers.ofString());
      assertEquals(200, review.statusCode());
      assertTrue(review.body().contains("score: 0.91"));
      assertTrue(review.body().contains("architect: stdout"));
    } finally {
      neuro.shutdownNow();
    }
  }
}
