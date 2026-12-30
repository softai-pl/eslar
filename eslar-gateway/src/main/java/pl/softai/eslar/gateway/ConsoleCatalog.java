package pl.softai.eslar.gateway;

import java.util.ArrayList;
import java.util.List;

/** Factory Method: path selects one console handler. */
public final class ConsoleCatalog {
  private final List<ConsoleHandler> handlers = new ArrayList<>();

  public void add(ConsoleHandler handler) {
    handlers.add(handler);
  }

  public ConsoleHandler find(String path) {
    for (ConsoleHandler handler : handlers) {
      if (handler.path().equals(path)) {
        return handler;
      }
    }
    return null;
  }
}
