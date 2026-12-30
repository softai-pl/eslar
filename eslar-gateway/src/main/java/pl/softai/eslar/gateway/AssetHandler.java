package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

final class AssetHandler implements ConsoleHandler {
  private final String path;
  private final String resource;
  private final String type;

  AssetHandler(String path, String resource, String type) {
    this.path = path;
    this.resource = resource;
    this.type = type;
  }

  @Override
  public String path() {
    return path;
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    try (InputStream in = AssetHandler.class.getResourceAsStream(resource)) {
      if (in == null) {
        ConsoleIo.send(exchange, 404, "text/plain; charset=utf-8", "missing " + resource);
        return;
      }
      ConsoleIo.send(exchange, 200, type, new String(in.readAllBytes(), StandardCharsets.UTF_8));
    }
  }
}
