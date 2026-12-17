package pl.softai.eslar.ingestion;

import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.common.VendorSignature;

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

  @Override
  public final VendorSignature signature() {
    return new VendorSignature("unlinked", "sdk is not linked");
  }
}
