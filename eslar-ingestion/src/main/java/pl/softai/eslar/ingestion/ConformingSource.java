package pl.softai.eslar.ingestion;

import java.nio.charset.StandardCharsets;

import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.common.VendorSignature;

/**
 * Maps one recorded document onto a {@link CanonicalEvent}. Does not open a connection.
 */
public abstract class ConformingSource implements TelemetrySource {
  private final String name;
  private final VendorSignature signature;

  protected ConformingSource(String name) {
    this(name, new VendorSignature("CanonicalEvent", "no vendor sdk"));
  }

  protected ConformingSource(String name, VendorSignature signature) {
    if (name == null || name.isEmpty()) {
      throw new IllegalArgumentException("source is required");
    }
    if (signature == null) {
      throw new IllegalArgumentException("signature is required");
    }
    this.name = name;
    this.signature = signature;
  }

  @Override
  public final String name() {
    return name;
  }

  @Override
  public final VendorSignature signature() {
    return signature;
  }

  @Override
  public final CanonicalEvent read(byte[] raw) {
    byte[] record = recordOf(raw);
    if (record == null || record.length == 0) {
      throw new IllegalArgumentException(name + " record does not match the canonical contract");
    }
    return new CanonicalEvent(name, record);
  }

  protected abstract byte[] recordOf(byte[] raw);

  protected final byte[] bytes(String text) {
    if (text == null || text.isEmpty()) {
      return null;
    }
    return text.getBytes(StandardCharsets.UTF_8);
  }
}
