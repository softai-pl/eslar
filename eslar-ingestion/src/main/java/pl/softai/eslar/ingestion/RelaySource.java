package pl.softai.eslar.ingestion;

import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.common.VendorSignature;

final class RelaySource implements TelemetrySource {
  private final String name;
  private final TelemetrySource delegate;

  RelaySource(String name, TelemetrySource delegate) {
    this.name = name;
    this.delegate = delegate;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public VendorSignature signature() {
    return delegate.signature();
  }

  @Override
  public CanonicalEvent read(byte[] raw) {
    try {
      CanonicalEvent event = delegate.read(raw);
      return new CanonicalEvent(name, event.body());
    } catch (IllegalArgumentException refused) {
      throw new IllegalArgumentException(name + " record does not match the canonical contract");
    }
  }
}
