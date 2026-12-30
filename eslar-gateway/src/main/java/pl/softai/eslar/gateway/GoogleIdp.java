package pl.softai.eslar.gateway;

import java.util.Map;

public final class GoogleIdp implements SocialIdp {
  @Override
  public String name() {
    return "google";
  }

  @Override
  public String oktaId(Map<String, String> flags) {
    return flags.getOrDefault("okta-idp-google", "google");
  }
}
