package pl.softai.eslar.connectors;

import pl.softai.eslar.common.VendorSignature;

/**
 * Maps one recorded document onto a sync marker. Does not open a connection.
 */
public abstract class ConformingAdapter implements ItsmAdapter {
  private final String name;
  private final VendorSignature signature;

  protected ConformingAdapter(String name, VendorSignature signature) {
    if (name == null || name.isEmpty()) {
      throw new IllegalArgumentException("source is required");
    }
    if (signature == null) {
      throw new IllegalArgumentException("signature is required");
    }
    this.name = name;
    this.signature = signature;
  }

  @Override
  public final String name() {
    return name;
  }

  @Override
  public final VendorSignature signature() {
    return signature;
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
