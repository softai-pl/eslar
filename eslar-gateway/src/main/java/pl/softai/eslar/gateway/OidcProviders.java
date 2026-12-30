package pl.softai.eslar.gateway;

import java.util.Map;

/** Factory Method: issuer selects Okta, loopback Okta, or UnlinkedOidc. */
public final class OidcProviders {
  private OidcProviders() {}

  public static OidcProvider open(Map<String, String> flags) {
    String issuer = flags == null ? null : flags.get("okta-issuer");
    if (issuer == null || issuer.isBlank()) {
      return new UnlinkedOidc();
    }
    if ("loopback".equals(issuer)) {
      return new LoopbackOidc();
    }
    return new OktaOidc(issuer, flags.getOrDefault("okta-client-id", ""), flags.getOrDefault("okta-client-secret", ""));
  }
}
