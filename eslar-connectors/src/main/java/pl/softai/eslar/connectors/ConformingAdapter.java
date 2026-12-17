package pl.softai.eslar.connectors;

/**
 * Maps one recorded document onto a sync marker. Does not open a connection.
 */
public abstract class ConformingAdapter implements ItsmAdapter {
  private final String name;

  protected ConformingAdapter(String name) {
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
  public final String sync(String document) {
    String identifier = identifierOf(document);
    if (identifier == null || identifier.isEmpty()) {
      throw new IllegalArgumentException(name + " record does not match the canonical contract");
    }
    return identifier;
  }

  protected abstract String identifierOf(String document);
}
