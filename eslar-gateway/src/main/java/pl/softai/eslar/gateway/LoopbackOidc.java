package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Local Okta stand-in. Same authorize/token/userinfo paths, with Google,
 * Microsoft, and Apple as federated buttons. Not a production tenant.
 */
public final class LoopbackOidc implements OidcProvider, AutoCloseable {
  private final HttpServer server;
  private final Map<String, Pending> codes = new ConcurrentHashMap<>();
  private final Map<String, SessionPrincipal> tokens = new ConcurrentHashMap<>();

  public LoopbackOidc() {
    try {
      this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    } catch (IOException failed) {
      throw new IllegalStateException("loopback oidc failed to bind", failed);
    }
    server.createContext("/v1/authorize", exchange -> {
      Map<String, String> query = query(exchange.getRequestURI().getRawQuery());
      String idp = query.getOrDefault("idp", "okta");
      if ("GET".equals(exchange.getRequestMethod()) && query.get("confirm") == null) {
        String page = loginPage(idp, exchange.getRequestURI().getRawQuery());
        byte[] bytes = page.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
        return;
      }
      String code = UUID.randomUUID().toString();
      codes.put(code, new Pending(
          query.getOrDefault("redirect_uri", ""),
          query.getOrDefault("code_challenge", ""),
          idp));
      String redirect = query.getOrDefault("redirect_uri", "")
          + "?code=" + enc(code)
          + "&state=" + enc(query.getOrDefault("state", ""));
      exchange.getResponseHeaders().set("Location", redirect);
      exchange.sendResponseHeaders(302, -1);
      exchange.close();
    });
    server.createContext("/v1/token", exchange -> {
      String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
      Map<String, String> form = query(body);
      Pending pending = codes.remove(form.getOrDefault("code", ""));
      if (pending == null || !pending.challenge.equals(Pkce.challenge(form.getOrDefault("code_verifier", "")))) {
        byte[] bytes = "{\"error\":\"invalid_grant\"}".getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(400, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
        return;
      }
      String access = UUID.randomUUID().toString();
      tokens.put(access, principal(pending.idp));
      byte[] bytes = ("{\"access_token\":\"" + access + "\",\"token_type\":\"Bearer\"}").getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().set("Content-Type", "application/json");
      exchange.sendResponseHeaders(200, bytes.length);
      exchange.getResponseBody().write(bytes);
      exchange.close();
    });
    server.createContext("/v1/userinfo", exchange -> {
      String auth = exchange.getRequestHeaders().getFirst("Authorization");
      String access = auth == null ? "" : auth.replace("Bearer ", "");
      SessionPrincipal principal = tokens.get(access);
      if (principal == null) {
        exchange.sendResponseHeaders(401, -1);
        exchange.close();
        return;
      }
      String json = "{\"sub\":\"" + principal.subject() + "\",\"email\":\"" + principal.email()
          + "\",\"name\":\"" + principal.name() + "\",\"groups\":[\"eslar-admin\"]}";
      byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
      exchange.getResponseHeaders().set("Content-Type", "application/json");
      exchange.sendResponseHeaders(200, bytes.length);
      exchange.getResponseBody().write(bytes);
      exchange.close();
    });
    server.start();
  }

  public String issuer() {
    return "http://127.0.0.1:" + server.getAddress().getPort();
  }

  @Override
  public String name() {
    return "okta-loopback";
  }

  @Override
  public boolean linked() {
    return true;
  }

  @Override
  public String authorizationUrl(String redirectUri, String state, String challenge, String idp) {
    return new OktaOidc(issuer(), "eslar-console", "").authorizationUrl(redirectUri, state, challenge, idp);
  }

  @Override
  public SessionPrincipal exchange(String redirectUri, String code, String verifier, String idp) {
    return new OktaOidc(issuer(), "eslar-console", "").exchange(redirectUri, code, verifier, idp);
  }

  @Override
  public void close() {
    server.stop(0);
  }

  private static SessionPrincipal principal(String idp) {
    String name = idp == null || idp.isBlank() ? "okta" : idp;
    return new SessionPrincipal(name + "-loopback", name + "@loopback.local", label(name), name, "admin");
  }

  private static String label(String idp) {
    return switch (idp) {
      case "google" -> "Google SSO";
      case "microsoft" -> "Microsoft SSO";
      case "apple" -> "Apple SSO";
      default -> "Okta";
    };
  }

  private static String loginPage(String idp, String query) {
    return "<!DOCTYPE html><html lang=\"pl\"><head><meta charset=\"utf-8\"><title>Okta loopback</title>"
        + "<style>body{margin:0;min-height:100vh;display:grid;place-items:center;background:#f3ead8;color:#14110d;"
        + "font:16px/1.45 ui-sans-serif,system-ui,sans-serif}main{width:min(420px,calc(100% - 32px));"
        + "background:#fff8ea;border:1px solid #d7c7a6;border-radius:18px;padding:24px}"
        + ".brand{letter-spacing:.16em;text-transform:uppercase;font-size:12px;color:#b45309}"
        + "a{display:block;text-align:center;background:#14110d;color:#f3ead8;text-decoration:none;"
        + "border-radius:999px;padding:12px 16px}</style></head><body>"
        + "<main><p class=\"brand\">Okta · lokalny issuer</p>"
        + "<h1>" + label(idp) + "</h1>"
        + "<p>To nie jest tenant Okta. Ten issuer na loopback kończy ten sam authorization code.</p>"
        + "<p><a href=\"/v1/authorize?" + query + "&confirm=1\">Kontynuuj jako " + label(idp) + "</a></p>"
        + "</main></body></html>";
  }

  private static Map<String, String> query(String raw) {
    return ConsoleIo.form(raw == null ? "" : raw.replace('?', '&'));
  }

  private static String enc(String value) {
    return URLEncoder.encode(value == null ? "" : value, StandardCharsets.UTF_8);
  }

  private record Pending(String redirect, String challenge, String idp) {}
}
