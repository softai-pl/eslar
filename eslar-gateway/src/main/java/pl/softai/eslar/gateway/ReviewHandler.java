package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import pl.softai.eslar.brain.NeuroSession;
import pl.softai.eslar.brain.ReviewMain;

final class ReviewHandler implements ConsoleHandler {
  private final Map<String, String> defaults;
  private final NeuroSession session;
  private final ReviewBoard board;

  ReviewHandler(Map<String, String> defaults, NeuroSession session, ReviewBoard board) {
    this.defaults = defaults;
    this.session = session;
    this.board = board;
  }

  @Override
  public String path() {
    return "/api/review";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    if (!"POST".equals(exchange.getRequestMethod())) {
      ConsoleIo.send(exchange, 405, "application/json; charset=utf-8", ConsoleIo.jsonError("POST required"));
      return;
    }
    try {
      Map<String, String> flags = new LinkedHashMap<>(defaults);
      Map<String, String> form = ConsoleIo.form(ConsoleIo.read(exchange));
      for (Map.Entry<String, String> field : form.entrySet()) {
        if (field.getValue() != null && !field.getValue().isBlank()) {
          flags.put(field.getKey(), field.getValue());
        }
      }
      if (filled(form, "source") && filled(form, "url")) {
        flags.remove("log");
        flags.remove("file");
      } else if (filled(form, "file")) {
        flags.remove("log");
      }
      List<String> notes = ReviewMain.review(flags, session);
      board.remember(notes);
      ConsoleIo.send(exchange, 200, "application/json; charset=utf-8", ConsoleIo.jsonNotes(notes));
    } catch (RuntimeException failed) {
      ConsoleIo.send(exchange, 400, "application/json; charset=utf-8", ConsoleIo.jsonError(failed.getMessage()));
    }
  }

  private static boolean filled(Map<String, String> form, String key) {
    String value = form.get(key);
    return value != null && !value.isBlank();
  }
}
