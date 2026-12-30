package pl.softai.eslar.gateway;

import java.util.Map;

/** Strategy (GoF): one social login that Okta federates. */
public interface SocialIdp {
  String name();

  String oktaId(Map<String, String> flags);
}
