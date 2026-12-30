package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;

/** Strategy (GoF): one console route handles one HTTP exchange. */
public interface ConsoleHandler {
  String path();

  void handle(HttpExchange exchange) throws IOException;
}
