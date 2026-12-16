package pl.softai.eslar.connectors;

public abstract class UnlinkedAdapter implements ItsmAdapter {
  private final String name;

  protected UnlinkedAdapter(String name) {
    this.name = name;
  }

  @Override
  public final String name() {
    return name;
  }

  @Override
  public final String sync(String marker) {
    throw new IllegalStateException(name + " sdk is not linked");
  }
}
