package pl.softai.eslar.ingestion;

import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.common.VendorSignature;

public interface TelemetrySource {
  String name();

  CanonicalEvent read(byte[] raw);

  VendorSignature signature();
}
