package pl.softai.eslar.ingestion;

import java.nio.charset.StandardCharsets;

import pl.softai.eslar.common.CanonicalEvent;

/**
 * Maps one recorded document onto a {@link CanonicalEvent}. Does not open a connection.
 */
public abstract class ConformingSource implements TelemetrySource {
  private final String name;

  protected ConformingSource(String name) {
    if (name == null || name.isEmpty()) {
      throw new IllegalArgumentException("source is required");
    }
    this.name = name;
  }

  @Override
  public final String name() {
    return name;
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
