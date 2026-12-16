package pl.softai.eslar.common;

import java.util.Arrays;

public final class CanonicalEvent {
  private final String source;
  private final byte[] body;

  public CanonicalEvent(String source, byte[] body) {
    if (source == null || source.isEmpty()) {
      throw new IllegalArgumentException("source is required");
    }
    this.source = source;
    this.body = body == null ? new byte[0] : body.clone();
  }

  public String source() {
    return source;
  }

  public byte[] body() {
    return body.clone();
  }

  @Override
  public boolean equals(Object other) {
    if (!(other instanceof CanonicalEvent event)) {
      return false;
    }
    return source.equals(event.source) && Arrays.equals(body, event.body);
  }

  @Override
  public int hashCode() {
    return 31 * source.hashCode() + Arrays.hashCode(body);
  }
}
