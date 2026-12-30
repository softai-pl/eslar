package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import pl.softai.eslar.learn.AlignMain;
import pl.softai.eslar.learn.AlignmentReport;

/** Records an operator note, or a linked teacher reply, as a lesson for the alignment head. */
final class TeachHandler implements ConsoleHandler {
  private final Map<String, String> defaults;

  TeachHandler(Map<String, String> defaults) {
    this.defaults = defaults;
  }

  @Override
  public String path() {
    return "/api/teach";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    if (!"POST".equals(exchange.getRequestMethod())) {
      ConsoleIo.send(exchange, 405, "application/json; charset=utf-8", ConsoleIo.jsonError("POST required"));
      return;
    }
    try {
      Map<String, String> flags = AlignHandler.merged(defaults, ConsoleIo.form(ConsoleIo.read(exchange)));
      AlignmentReport report = AlignMain.align(flags);
      List<String> lines = new ArrayList<>(report.lines());
      lines.addAll(AlignMain.teach(flags, report));
      ConsoleIo.send(exchange, 200, "application/json; charset=utf-8", ConsoleIo.jsonNotes(lines));
    } catch (RuntimeException failed) {
      ConsoleIo.send(exchange, 400, "application/json; charset=utf-8", ConsoleIo.jsonError(failed.getMessage()));
    }
  }
}
