package pl.softai.eslar.gateway;

import java.util.Map;

public final class MicrosoftIdp implements SocialIdp {
  @Override
  public String name() {
    return "microsoft";
  }

  @Override
  public String oktaId(Map<String, String> flags) {
    return flags.getOrDefault("okta-idp-microsoft", "microsoft");
  }
}
