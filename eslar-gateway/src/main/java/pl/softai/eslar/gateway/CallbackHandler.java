package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.Map;

final class CallbackHandler implements ConsoleHandler {
  private final OidcProvider oidc;
  private final SessionStore sessions;

  CallbackHandler(OidcProvider oidc, SessionStore sessions) {
    this.oidc = oidc;
    this.sessions = sessions;
  }

  @Override
  public String path() {
    return "/callback";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    Map<String, String> query = ConsoleIo.query(exchange);
    SessionStore.PendingLogin pending = sessions.take(query.getOrDefault("state", ""));
    if (pending == null) {
      ConsoleIo.send(exchange, 400, "text/plain; charset=utf-8", "login state is unknown");
      return;
    }
    try {
      SessionPrincipal principal = oidc.exchange(
          LoginStartHandler.redirectUri(exchange),
          query.getOrDefault("code", ""),
          pending.verifier(),
          pending.idp());
      String id = sessions.open(principal);
      ConsoleIo.redirect(exchange, "/", "eslar_session=" + id + "; Path=/; HttpOnly; SameSite=Lax");
    } catch (RuntimeException failed) {
      ConsoleIo.send(exchange, 400, "text/plain; charset=utf-8", failed.getMessage());
    }
  }
}
