package pl.softai.eslar.gateway;

/** Strategy (GoF): Okta, loopback Okta, or an unlinked provider. */
public interface OidcProvider {
  String name();

  boolean linked();

  String authorizationUrl(String redirectUri, String state, String challenge, String idp);

  SessionPrincipal exchange(String redirectUri, String code, String verifier, String idp);
}
