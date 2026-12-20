package pl.softai.eslar.brain;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.proto.NeuroScoreGrpc;
import pl.softai.eslar.proto.ScoreRequest;
import com.google.protobuf.ByteString;

/** Bridge (GoF) from a canonical event to the eslar-neuro gRPC head. */
public final class GrpcNeuroScorer implements EventScorer, AutoCloseable {
  private final ManagedChannel channel;
  private final NeuroScoreGrpc.NeuroScoreBlockingStub stub;

  public GrpcNeuroScorer(String target) {
    this.channel = ManagedChannelBuilder.forTarget(target).usePlaintext().build();
    this.stub = NeuroScoreGrpc.newBlockingStub(channel);
  }

  @Override
  public float score(CanonicalEvent event) {
    return stub.score(ScoreRequest.newBuilder().setPayload(ByteString.copyFrom(event.body())).build()).getScore();
  }

  @Override
  public void close() {
    channel.shutdownNow();
  }
}
