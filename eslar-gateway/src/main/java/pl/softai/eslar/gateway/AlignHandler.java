package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import pl.softai.eslar.learn.AlignMain;
import pl.softai.eslar.learn.AlignPublisher;
import pl.softai.eslar.learn.AlignmentReport;

/** Shows what the logs say against the documentation of one system. */
final class AlignHandler implements ConsoleHandler {
  private final Map<String, String> defaults;

  AlignHandler(Map<String, String> defaults) {
    this.defaults = defaults;
  }

  @Override
  public String path() {
    return "/api/align";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    if (!"POST".equals(exchange.getRequestMethod())) {
      ConsoleIo.send(exchange, 405, "application/json; charset=utf-8", ConsoleIo.jsonError("POST required"));
      return;
    }
    try {
      Map<String, String> flags = merged(defaults, ConsoleIo.form(ConsoleIo.read(exchange)));
      AlignmentReport report = AlignMain.align(flags);
      ConsoleIo.send(exchange, 200, "application/json; charset=utf-8", ConsoleIo.jsonNotes(AlignPublisher.publish(flags, report)));
    } catch (RuntimeException failed) {
      ConsoleIo.send(exchange, 400, "application/json; charset=utf-8", ConsoleIo.jsonError(failed.getMessage()));
    }
  }

  static Map<String, String> merged(Map<String, String> defaults, Map<String, String> form) {
    Map<String, String> flags = new LinkedHashMap<>(defaults);
    for (Map.Entry<String, String> field : form.entrySet()) {
      if (field.getValue() != null && !field.getValue().isBlank()) {
        flags.put(field.getKey(), field.getValue());
      }
    }
    return flags;
  }
}
