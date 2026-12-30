package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import pl.softai.eslar.connectors.AdapterCatalog;
import pl.softai.eslar.ingestion.SourceCatalog;
import pl.softai.eslar.learn.TeacherCatalog;

final class CatalogHandler implements ConsoleHandler {
  @Override
  public String path() {
    return "/api/catalog";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    SourceCatalog sources = new SourceCatalog();
    SourceCatalog.registerStandard(sources);
    AdapterCatalog adapters = new AdapterCatalog();
    AdapterCatalog.registerStandard(adapters);
    TeacherCatalog teachers = new TeacherCatalog();
    TeacherCatalog.registerStandard(teachers);
    Map<String, String> body = new LinkedHashMap<>();
    body.put("sources", String.join(",", sources.names()));
    body.put("adapters", String.join(",", adapters.names()));
    body.put("teachers", String.join(",", teachers.names()));
    ConsoleIo.send(exchange, 200, "application/json; charset=utf-8", ConsoleIo.json(body));
  }
}
