package pl.softai.eslar.ingestion;

import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.common.VendorSignature;

public final class LoopbackSource implements TelemetrySource {
  @Override
  public String name() {
    return "loopback";
  }

  @Override
  public CanonicalEvent read(byte[] raw) {
    return new CanonicalEvent(name(), raw);
  }

  @Override
  public VendorSignature signature() {
    return new VendorSignature("in-process echo", "no vendor sdk");
  }
}
