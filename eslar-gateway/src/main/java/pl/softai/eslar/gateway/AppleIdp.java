package pl.softai.eslar.gateway;

import java.util.Map;

public final class AppleIdp implements SocialIdp {
  @Override
  public String name() {
    return "apple";
  }

  @Override
  public String oktaId(Map<String, String> flags) {
    return flags.getOrDefault("okta-idp-apple", "apple");
  }
}
