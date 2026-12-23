package pl.softai.eslar.brain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.proto.NeuroScoreGrpc;
import pl.softai.eslar.proto.ScoreReply;
import pl.softai.eslar.proto.ScoreRequest;

class ReviewRunTest {
  @TempDir Path workspace;

  @Test
  void reviewsAFileEventThroughTheRemoteHead() throws Exception {
    Path event = workspace.resolve("node.log");
    Files.writeString(event, "disk full", StandardCharsets.UTF_8);
    Server server = startHead(0.81f);
    try (AttachedNeuro neuro = new AttachedNeuro("127.0.0.1:" + server.getPort())) {
      List<String> notes = new ReviewRun().execute(new FileEventSource(event), neuro);
      assertEquals("score: 0.81", notes.get(0));
      assertTrue(notes.contains("architect: stdout"));
      assertTrue(notes.contains("secops: stdout"));
    } finally {
      server.shutdownNow();
    }
  }

  @Test
  void reviewsTheLastCompactLogLineThroughLiveRead() throws Exception {
    Path log = workspace.resolve("node.compact.log");
    Files.writeString(
        log,
        "Timestamp               Ty Process[PID:TID]\n"
            + "2026-12-23 14:00:00.000 Df kernel[1:2] cache warm and ready\n"
            + "2026-12-23 14:00:01.000 E kernel[1:2] disk full on volume\n",
        StandardCharsets.UTF_8);
    CanonicalBytes event = new CanonicalBytes(new CompactLogEventSource(log).read().body());
    assertEquals("E disk full on volume", event.text());
    Path live = workspace.resolve("event.log");
    Files.writeString(live, event.text(), StandardCharsets.UTF_8);
    Server server = ServerBuilder.forPort(0)
        .addService(new NeuroScoreGrpc.NeuroScoreImplBase() {
          @Override
          public void score(ScoreRequest request, StreamObserver<ScoreReply> observer) {
            String payload = new String(request.getPayload().toByteArray(), StandardCharsets.UTF_8);
            observer.onNext(ScoreReply.newBuilder().setScore(payload.contains("disk full") ? 0.91f : 0.11f).build());
            observer.onCompleted();
          }
        })
        .build()
        .start();
    try (AttachedNeuro neuro = new AttachedNeuro("127.0.0.1:" + server.getPort())) {
      List<String> notes = new ReviewRun()
          .execute(new LiveEventSource("stdout", LinkTarget.http(live.toUri().toString(), ""), ""), neuro);
      assertEquals("score: 0.91", notes.get(0));
    } finally {
      server.shutdownNow();
    }
  }

  private static Server startHead(float score) throws Exception {
    return ServerBuilder.forPort(0)
        .addService(new NeuroScoreGrpc.NeuroScoreImplBase() {
          @Override
          public void score(ScoreRequest request, StreamObserver<ScoreReply> observer) {
            observer.onNext(ScoreReply.newBuilder().setScore(score).build());
            observer.onCompleted();
          }
        })
        .build()
        .start();
  }

  private record CanonicalBytes(byte[] body) {
    String text() {
      return new String(body, StandardCharsets.UTF_8);
    }
  }
}
