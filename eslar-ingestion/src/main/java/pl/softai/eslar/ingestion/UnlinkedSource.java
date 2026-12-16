package pl.softai.eslar.ingestion;

import pl.softai.eslar.common.CanonicalEvent;

public abstract class UnlinkedSource implements TelemetrySource {
  private final String name;

  protected UnlinkedSource(String name) {
    this.name = name;
  }

  @Override
  public final String name() {
    return name;
  }

  @Override
  public final CanonicalEvent read(byte[] raw) {
    throw new IllegalStateException(name + " sdk is not linked");
  }
}
