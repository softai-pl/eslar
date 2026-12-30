package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

final class SessionHandler implements ConsoleHandler {
  private final OidcProvider oidc;
  private final SessionStore sessions;

  SessionHandler(OidcProvider oidc, SessionStore sessions) {
    this.oidc = oidc;
    this.sessions = sessions;
  }

  @Override
  public String path() {
    return "/api/session";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    SessionPrincipal principal = sessions.find(ConsoleIo.cookie(exchange, "eslar_session"));
    Map<String, String> body = new LinkedHashMap<>();
    body.put("linked", Boolean.toString(oidc.linked()));
    body.put("provider", oidc.name());
    if (principal == null) {
      body.put("signedIn", "false");
    } else {
      body.put("signedIn", "true");
      body.put("email", principal.email());
      body.put("name", principal.name());
      body.put("idp", principal.idp());
      body.put("role", principal.role());
    }
    ConsoleIo.send(exchange, 200, "application/json; charset=utf-8", ConsoleIo.json(body));
  }
}
