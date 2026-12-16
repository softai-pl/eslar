package pl.softai.eslar.ingestion;

import pl.softai.eslar.common.CanonicalEvent;

public final class LoopbackSource implements TelemetrySource {
  @Override
  public String name() {
    return "loopback";
  }

  @Override
  public CanonicalEvent read(byte[] raw) {
    return new CanonicalEvent(name(), raw);
  }
}
