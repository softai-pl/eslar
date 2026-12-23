package pl.softai.eslar.brain;

import com.google.protobuf.ByteString;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import pl.softai.eslar.proto.NeuroScoreGrpc;
import pl.softai.eslar.proto.ScoreRequest;

/** Starts eslar-neuro, waits until Score answers, then stops the child process. */
public final class SpawnedNeuro implements NeuroSession {
  private final String target;
  private final Process process;

  public SpawnedNeuro(String python, Path neuroRoot, String listen, Path weights) {
    if (python == null || python.isBlank() || neuroRoot == null || listen == null || listen.isBlank()) {
      throw new IllegalArgumentException("python, neuro root, and listen address are required");
    }
    this.target = listen;
    this.process = start(python, neuroRoot, listen, weights);
    try {
      awaitReady(listen);
    } catch (RuntimeException failed) {
      close();
      throw failed;
    }
  }

  @Override
  public String target() {
    return target;
  }

  @Override
  public void close() {
    process.destroy();
    try {
      if (!process.waitFor(2, java.util.concurrent.TimeUnit.SECONDS)) {
        process.destroyForcibly();
      }
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
      process.destroyForcibly();
    }
  }

  private static Process start(String python, Path neuroRoot, String listen, Path weights) {
    List<String> command = new ArrayList<>();
    command.add(python);
    command.add("-m");
    command.add("softai_eslar_neuro.server");
    command.add("--listen");
    command.add(listen);
    if (weights != null) {
      command.add("--weights");
      command.add(weights.toString());
    }
    ProcessBuilder builder = new ProcessBuilder(command);
    builder.directory(neuroRoot.toFile());
    builder.redirectErrorStream(true);
    builder.redirectOutput(ProcessBuilder.Redirect.DISCARD);
    Map<String, String> env = builder.environment();
    env.put("PYTHONPATH", neuroRoot.toString());
    env.put("PYTHONUNBUFFERED", "1");
    try {
      return builder.start();
    } catch (IOException failed) {
      throw new IllegalStateException("eslar-neuro failed to start: " + failed.getMessage(), failed);
    }
  }

  private static void awaitReady(String listen) {
    ManagedChannel channel = ManagedChannelBuilder.forTarget(listen).usePlaintext().build();
    try {
      NeuroScoreGrpc.NeuroScoreBlockingStub stub = NeuroScoreGrpc.newBlockingStub(channel);
      RuntimeException last = null;
      for (int attempt = 0; attempt < 40; attempt++) {
        try {
          stub.score(ScoreRequest.newBuilder().setPayload(ByteString.copyFromUtf8("ready")).build());
          return;
        } catch (RuntimeException failed) {
          last = failed;
          try {
            Thread.sleep(250);
          } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("interrupted while waiting for eslar-neuro", interrupted);
          }
        }
      }
      throw new IllegalStateException("eslar-neuro did not become ready on " + listen, last);
    } finally {
      channel.shutdownNow();
    }
  }
}
