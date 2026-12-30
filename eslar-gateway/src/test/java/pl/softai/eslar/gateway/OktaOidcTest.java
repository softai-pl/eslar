package pl.softai.eslar.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class OktaOidcTest {
  @Test
  void authorizationUrlCarriesPkceAndSocialIdp() {
    OktaOidc oidc = new OktaOidc("https://example.okta.com/oauth2/default", "eslar", "");
    String url = oidc.authorizationUrl("http://127.0.0.1:8088/callback", "state-1", "challenge-1", "apple");
    assertTrue(url.startsWith("https://example.okta.com/oauth2/default/v1/authorize?"));
    assertTrue(url.contains("code_challenge=challenge-1"));
    assertTrue(url.contains("idp=apple"));
    assertEquals("okta", oidc.name());
  }

  @Test
  void factoryKeepsUnlinkedWhenIssuerIsMissing() {
    assertEquals("unlinked", OidcProviders.open(java.util.Map.of()).name());
  }
}
