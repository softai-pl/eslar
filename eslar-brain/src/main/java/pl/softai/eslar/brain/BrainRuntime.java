package pl.softai.eslar.brain;

/** Factory Method: compose Consensus with the gRPC head when a target is supplied. */
public final class BrainRuntime {
  private BrainRuntime() {}

  public static Consensus consensus(EventScorer scorer) {
    return new Consensus(scorer);
  }

  public static Consensus local() {
    return new Consensus(new LengthScorer());
  }

  public static Consensus remote(String target) {
    return new Consensus(new GrpcNeuroScorer(target));
  }
}
