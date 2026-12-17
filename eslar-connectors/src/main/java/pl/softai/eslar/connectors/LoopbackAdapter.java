package pl.softai.eslar.connectors;

import pl.softai.eslar.common.VendorSignature;

public final class LoopbackAdapter implements ItsmAdapter {
  @Override
  public String name() {
    return "loopback";
  }

  @Override
  public String sync(String marker) {
    return marker;
  }

  @Override
  public VendorSignature signature() {
    return new VendorSignature("in-process echo", "no vendor sdk");
  }
}
