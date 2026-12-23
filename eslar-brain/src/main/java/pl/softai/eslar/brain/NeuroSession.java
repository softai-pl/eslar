package pl.softai.eslar.brain;

/** Strategy (GoF): a reachable eslar-neuro target, attached or spawned. */
public interface NeuroSession extends AutoCloseable {
  String target();

  @Override
  void close();
}
