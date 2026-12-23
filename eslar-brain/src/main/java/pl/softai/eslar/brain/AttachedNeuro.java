package pl.softai.eslar.brain;

/** Uses an already listening eslar-neuro process. */
public final class AttachedNeuro implements NeuroSession {
  private final String target;

  public AttachedNeuro(String target) {
    if (target == null || target.isBlank()) {
      throw new IllegalArgumentException("neuro target is required");
    }
    this.target = target;
  }

  @Override
  public String target() {
    return target;
  }

  @Override
  public void close() {}
}
