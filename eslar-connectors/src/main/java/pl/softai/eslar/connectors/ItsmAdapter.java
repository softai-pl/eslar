package pl.softai.eslar.connectors;

public interface ItsmAdapter {
  String name();

  String sync(String marker);
}
