package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class LoginHandler implements ConsoleHandler {
  @Override
  public String path() {
    return "/login";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    try (InputStream in = LoginHandler.class.getResourceAsStream("/console/login.html")) {
      if (in == null) {
        ConsoleIo.send(exchange, 500, "text/plain; charset=utf-8", "login page is missing");
        return;
      }
      ConsoleIo.send(exchange, 200, "text/html; charset=utf-8", new String(in.readAllBytes(), StandardCharsets.UTF_8));
    }
  }
}
