package pl.softai.eslar.connectors;

import pl.softai.eslar.common.VendorSignature;

public interface ItsmAdapter {
  String name();

  String sync(String marker);

  VendorSignature signature();
}
