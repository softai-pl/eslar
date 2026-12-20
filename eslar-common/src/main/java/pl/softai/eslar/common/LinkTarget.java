package pl.softai.eslar.common;

/**
 * Where a live vendor call goes. Secrets stay in this object and are not logged.
 */
public record LinkTarget(
    String baseUrl,
    String token,
    String user,
    String secret,
    String scope,
    String query) {

  public LinkTarget {
    if (baseUrl == null || baseUrl.isBlank()) {
      throw new IllegalArgumentException("baseUrl is required");
    }
    token = token == null ? "" : token;
    user = user == null ? "" : user;
    secret = secret == null ? "" : secret;
    scope = scope == null ? "" : scope;
    query = query == null ? "" : query;
  }

  public static LinkTarget http(String baseUrl, String token) {
    return new LinkTarget(baseUrl, token, "", "", "", "");
  }

  public String root() {
    String url = baseUrl.trim();
    while (url.endsWith("/")) {
      url = url.substring(0, url.length() - 1);
    }
    return url;
  }

  public String requireScope() {
    if (scope.isBlank()) {
      throw new IllegalArgumentException("scope is required");
    }
    return scope;
  }
}
