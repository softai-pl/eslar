package pl.softai.eslar.gateway;

public final class UnlinkedOidc {
  public void authenticate() {
    throw new IllegalStateException("oidc provider is not linked");
  }
}
