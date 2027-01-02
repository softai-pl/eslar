package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import pl.softai.eslar.learn.LearnCatalog;
import pl.softai.eslar.learn.LearnCatalogs;

/** Shows the local SQLite ledger of teacher lessons. */
final class LessonsHandler implements ConsoleHandler {
  private final Map<String, String> defaults;

  LessonsHandler(Map<String, String> defaults) {
    this.defaults = defaults;
  }

  @Override
  public String path() {
    return "/api/lessons";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    try {
      Map<String, String> flags = AlignHandler.merged(defaults, Map.of());
      LearnCatalog catalog = LearnCatalogs.open(flags);
      List<String> lines = catalog == null ? List.of("catalog: unlinked") : catalog.recentLessons(20);
      if (lines.isEmpty()) {
        lines = List.of("catalog: empty");
      }
      ConsoleIo.send(exchange, 200, "application/json; charset=utf-8", ConsoleIo.jsonNotes(lines));
    } catch (RuntimeException failed) {
      ConsoleIo.send(exchange, 400, "application/json; charset=utf-8", ConsoleIo.jsonError(failed.getMessage()));
    }
  }
}
