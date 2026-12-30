package pl.softai.eslar.gateway;

import java.util.ArrayList;
import java.util.List;

/** Factory Method: login button name selects one social IdP. */
public final class SocialIdpCatalog {
  private final List<SocialIdp> idps = new ArrayList<>();

  public void add(SocialIdp idp) {
    idps.add(idp);
  }

  public SocialIdp find(String name) {
    for (SocialIdp idp : idps) {
      if (idp.name().equals(name)) {
        return idp;
      }
    }
    return null;
  }

  public List<SocialIdp> all() {
    return List.copyOf(idps);
  }

  public static SocialIdpCatalog standard() {
    SocialIdpCatalog catalog = new SocialIdpCatalog();
    catalog.add(new GoogleIdp());
    catalog.add(new MicrosoftIdp());
    catalog.add(new AppleIdp());
    return catalog;
  }
}
