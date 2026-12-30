package pl.softai.eslar.gateway;

/** Signed-in operator. Role comes from the IdP groups claim. */
public record SessionPrincipal(String subject, String email, String name, String idp, String role) {
  public SessionPrincipal {
    if (subject == null || subject.isBlank()) {
      throw new IllegalArgumentException("subject is required");
    }
    email = email == null ? "" : email;
    name = name == null || name.isBlank() ? email : name;
    idp = idp == null || idp.isBlank() ? "okta" : idp;
    role = role == null || role.isBlank() ? "operator" : role;
  }

  public boolean admin() {
    return "admin".equals(role);
  }
}
