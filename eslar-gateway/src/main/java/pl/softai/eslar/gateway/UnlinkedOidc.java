package pl.softai.eslar.gateway;

public final class UnlinkedOidc implements OidcProvider {
  @Override
  public String name() {
    return "unlinked";
  }

  @Override
  public boolean linked() {
    return false;
  }

  public void authenticate() {
    throw new IllegalStateException("oidc provider is not linked");
  }

  @Override
  public String authorizationUrl(String redirectUri, String state, String challenge, String idp) {
    authenticate();
    return "";
  }

  @Override
  public SessionPrincipal exchange(String redirectUri, String code, String verifier, String idp) {
    authenticate();
    return null;
  }
}
