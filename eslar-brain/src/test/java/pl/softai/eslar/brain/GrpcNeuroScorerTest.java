package pl.softai.eslar.brain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.proto.NeuroScoreGrpc;
import pl.softai.eslar.proto.ScoreReply;
import pl.softai.eslar.proto.ScoreRequest;

class GrpcNeuroScorerTest {
  @Test
  void scoresTheEventBodyOverGrpc() throws Exception {
    Server server = ServerBuilder.forPort(0)
        .addService(new NeuroScoreGrpc.NeuroScoreImplBase() {
          @Override
          public void score(ScoreRequest request, StreamObserver<ScoreReply> observer) {
            observer.onNext(ScoreReply.newBuilder().setScore(request.getPayload().size()).build());
            observer.onCompleted();
          }
        })
        .build()
        .start();
    try (GrpcNeuroScorer scorer = new GrpcNeuroScorer("127.0.0.1:" + server.getPort())) {
      float measured = scorer.score(new CanonicalEvent("stdout", new byte[] {1, 2, 3, 4}));
      assertEquals(4.0f, measured);
    } finally {
      server.shutdownNow();
    }
  }

  @Test
  void lengthScorerReadsTheBody() {
    assertEquals(3.0f, new LengthScorer().score(new CanonicalEvent("stdout", new byte[] {9, 8, 7})));
  }

  @Test
  void consensusReviewsTheGrpcScore() throws Exception {
    Server server = ServerBuilder.forPort(0)
        .addService(new NeuroScoreGrpc.NeuroScoreImplBase() {
          @Override
          public void score(ScoreRequest request, StreamObserver<ScoreReply> observer) {
            observer.onNext(ScoreReply.newBuilder().setScore(0.75f).build());
            observer.onCompleted();
          }
        })
        .build()
        .start();
    AgentCatalog catalog = new AgentCatalog();
    AgentCatalog.registerStandard(catalog);
    try (GrpcNeuroScorer scorer = new GrpcNeuroScorer("127.0.0.1:" + server.getPort())) {
      var notes = BrainRuntime.consensus(scorer)
          .review(catalog.all(), new CanonicalEvent("stdout", "disk full".getBytes()));
      assertEquals("score: 0.75", notes.get(0));
      assertTrue(notes.contains("architect: stdout"));
    } finally {
      server.shutdownNow();
    }
  }
}
