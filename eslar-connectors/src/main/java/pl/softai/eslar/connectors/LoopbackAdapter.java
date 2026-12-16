package pl.softai.eslar.connectors;

public final class LoopbackAdapter implements ItsmAdapter {
  @Override
  public String name() {
    return "loopback";
  }

  @Override
  public String sync(String marker) {
    return marker;
  }
}
