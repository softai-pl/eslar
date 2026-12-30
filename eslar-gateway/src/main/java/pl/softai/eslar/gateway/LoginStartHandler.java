package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.Map;

final class LoginStartHandler implements ConsoleHandler {
  private final OidcProvider oidc;
  private final SessionStore sessions;
  private final SocialIdpCatalog idps;
  private final Map<String, String> flags;

  LoginStartHandler(OidcProvider oidc, SessionStore sessions, SocialIdpCatalog idps, Map<String, String> flags) {
    this.oidc = oidc;
    this.sessions = sessions;
    this.idps = idps;
    this.flags = flags;
  }

  @Override
  public String path() {
    return "/login/start";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    if (!oidc.linked()) {
      ConsoleIo.send(exchange, 409, "text/plain; charset=utf-8", "oidc provider is not linked");
      return;
    }
    Map<String, String> query = ConsoleIo.query(exchange);
    String idpName = query.getOrDefault("idp", "okta");
    String oktaIdp = idpName;
    if (!"okta".equals(idpName)) {
      SocialIdp idp = idps.find(idpName);
      if (idp == null) {
        ConsoleIo.send(exchange, 400, "text/plain; charset=utf-8", "unknown idp");
        return;
      }
      oktaIdp = idp.oktaId(flags);
    }
    String verifier = Pkce.verifier();
    String state = Pkce.state();
    sessions.remember(state, new SessionStore.PendingLogin(verifier, idpName));
    String redirect = redirectUri(exchange);
    ConsoleIo.redirect(exchange, oidc.authorizationUrl(redirect, state, Pkce.challenge(verifier), oktaIdp));
  }

  static String redirectUri(HttpExchange exchange) {
    String host = exchange.getRequestHeaders().getFirst("Host");
    return "http://" + host + "/callback";
  }
}
