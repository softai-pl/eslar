package pl.softai.eslar.ingestion;

import pl.softai.eslar.common.CanonicalEvent;

public interface TelemetrySource {
  String name();

  CanonicalEvent read(byte[] raw);
}
