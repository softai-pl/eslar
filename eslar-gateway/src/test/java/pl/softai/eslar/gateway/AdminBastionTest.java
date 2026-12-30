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
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import pl.softai.eslar.bastion.BastionServer;
import pl.softai.eslar.bastion.MfaAuditLog;
import pl.softai.eslar.brain.AttachedNeuro;
import pl.softai.eslar.proto.NeuroScoreGrpc;
import pl.softai.eslar.proto.ScoreReply;
import pl.softai.eslar.proto.ScoreRequest;

class AdminBastionTest {
  @Test
  void adminReportsTheLoopbackBastion() throws Exception {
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
    try (BastionServer bastion = new BastionServer("127.0.0.1:0", "eslar", "loopback", new MfaAuditLog());
        AttachedNeuro session = new AttachedNeuro("127.0.0.1:" + neuro.getPort());
        ConsoleServer console = new ConsoleServer("127.0.0.1:0", flags, session)) {
      flags.put("bastion-listen", bastion.listen());
      HttpResponse<String> admin = HttpClient.newHttpClient().send(
          HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + console.port() + "/api/admin")).GET().build(),
          HttpResponse.BodyHandlers.ofString());
      assertEquals(200, admin.statusCode());
      assertTrue(admin.body().contains(bastion.listen()));
      assertTrue(admin.body().contains("\"cluster\""));
    } finally {
      neuro.shutdownNow();
    }
  }
}
