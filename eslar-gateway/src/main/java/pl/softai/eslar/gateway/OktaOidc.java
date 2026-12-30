package pl.softai.eslar.gateway;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/** Bridge (GoF) to a real Okta authorization server. */
public final class OktaOidc implements OidcProvider {
  private final String issuer;
  private final String clientId;
  private final String clientSecret;
  private final HttpClient http;

  public OktaOidc(String issuer, String clientId, String clientSecret) {
    if (issuer == null || issuer.isBlank() || clientId == null || clientId.isBlank()) {
      throw new IllegalArgumentException("okta issuer and client id are required");
    }
    this.issuer = trim(issuer);
    this.clientId = clientId;
    this.clientSecret = clientSecret == null ? "" : clientSecret;
    this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
  }

  @Override
  public String name() {
    return "okta";
  }

  @Override
  public boolean linked() {
    return true;
  }

  @Override
  public String authorizationUrl(String redirectUri, String state, String challenge, String idp) {
    StringBuilder url = new StringBuilder(issuer)
        .append("/v1/authorize?client_id=").append(enc(clientId))
        .append("&response_type=code")
        .append("&scope=").append(enc("openid profile email groups"))
        .append("&redirect_uri=").append(enc(redirectUri))
        .append("&state=").append(enc(state))
        .append("&code_challenge=").append(enc(challenge))
        .append("&code_challenge_method=S256");
    if (idp != null && !idp.isBlank() && !"okta".equals(idp)) {
      url.append("&idp=").append(enc(idp));
    }
    return url.toString();
  }

  @Override
  public SessionPrincipal exchange(String redirectUri, String code, String verifier, String idp) {
    String body = "grant_type=authorization_code"
        + "&code=" + enc(code)
        + "&redirect_uri=" + enc(redirectUri)
        + "&client_id=" + enc(clientId)
        + "&code_verifier=" + enc(verifier);
    if (!clientSecret.isBlank()) {
      body += "&client_secret=" + enc(clientSecret);
    }
    String token = post(issuer + "/v1/token", body);
    String access = OidcJson.text(token, "access_token");
    if (access.isBlank()) {
      throw new IllegalStateException("okta token response has no access_token");
    }
    String user = get(issuer + "/v1/userinfo", access);
    String role = OidcJson.group(user, "eslar-admin") ? "admin" : "operator";
    return new SessionPrincipal(
        first(OidcJson.text(user, "sub"), "okta-user"),
        OidcJson.text(user, "email"),
        first(OidcJson.text(user, "name"), OidcJson.text(user, "email")),
        idp == null || idp.isBlank() ? "okta" : idp,
        role);
  }

  private String post(String url, String body) {
    try {
      HttpResponse<String> response = http.send(
          HttpRequest.newBuilder(URI.create(url))
              .timeout(Duration.ofSeconds(20))
              .header("Content-Type", "application/x-www-form-urlencoded")
              .header("Accept", "application/json")
              .POST(HttpRequest.BodyPublishers.ofString(body))
              .build(),
          HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() >= 300) {
        throw new IllegalStateException("okta token HTTP " + response.statusCode());
      }
      return response.body();
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("okta token interrupted", interrupted);
    } catch (Exception failed) {
      throw new IllegalStateException("okta token failed: " + failed.getMessage(), failed);
    }
  }

  private String get(String url, String access) {
    try {
      HttpResponse<String> response = http.send(
          HttpRequest.newBuilder(URI.create(url))
              .timeout(Duration.ofSeconds(20))
              .header("Authorization", "Bearer " + access)
              .header("Accept", "application/json")
              .GET()
              .build(),
          HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() >= 300) {
        throw new IllegalStateException("okta userinfo HTTP " + response.statusCode());
      }
      return response.body();
    } catch (InterruptedException interrupted) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("okta userinfo interrupted", interrupted);
    } catch (Exception failed) {
      throw new IllegalStateException("okta userinfo failed: " + failed.getMessage(), failed);
    }
  }

  private static String enc(String value) {
    return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
  }

  private static String trim(String issuer) {
    String url = issuer.trim();
    while (url.endsWith("/")) {
      url = url.substring(0, url.length() - 1);
    }
    return url;
  }

  private static String first(String value, String fallback) {
    return value == null || value.isBlank() ? fallback : value;
  }
}
