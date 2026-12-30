package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;

final class LogoutHandler implements ConsoleHandler {
  private final SessionStore sessions;

  LogoutHandler(SessionStore sessions) {
    this.sessions = sessions;
  }

  @Override
  public String path() {
    return "/logout";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    sessions.close(ConsoleIo.cookie(exchange, "eslar_session"));
    ConsoleIo.redirect(exchange, "/login", "eslar_session=; Path=/; Max-Age=0");
  }
}
