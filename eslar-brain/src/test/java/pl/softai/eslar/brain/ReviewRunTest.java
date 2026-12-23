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
import pl.softai.eslar.proto.NeuroScoreGrpc;
import pl.softai.eslar.proto.ScoreReply;
import pl.softai.eslar.proto.ScoreRequest;

class ReviewRunTest {
  @TempDir Path workspace;

  @Test
  void reviewsAFileEventThroughTheRemoteHead() throws Exception {
    Path event = workspace.resolve("node.log");
    Files.writeString(event, "disk full", StandardCharsets.UTF_8);
    Server server = ServerBuilder.forPort(0)
        .addService(new NeuroScoreGrpc.NeuroScoreImplBase() {
          @Override
          public void score(ScoreRequest request, StreamObserver<ScoreReply> observer) {
            observer.onNext(ScoreReply.newBuilder().setScore(0.81f).build());
            observer.onCompleted();
          }
        })
        .build()
        .start();
    try (AttachedNeuro neuro = new AttachedNeuro("127.0.0.1:" + server.getPort())) {
      List<String> notes = new ReviewRun().execute(new FileEventSource(event), neuro);
      assertEquals("score: 0.81", notes.get(0));
      assertTrue(notes.contains("architect: stdout"));
      assertTrue(notes.contains("secops: stdout"));
    } finally {
      server.shutdownNow();
    }
  }
}
