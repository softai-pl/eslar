package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;
import pl.softai.eslar.connectors.AdapterCatalog;
import pl.softai.eslar.ingestion.SourceCatalog;

final class AdminHandler implements ConsoleHandler {
  private final Map<String, String> flags;
  private final OidcProvider oidc;
  private final SessionStore sessions;

  AdminHandler(Map<String, String> flags, OidcProvider oidc, SessionStore sessions) {
    this.flags = flags;
    this.oidc = oidc;
    this.sessions = sessions;
  }

  @Override
  public String path() {
    return "/api/admin";
  }

  @Override
  public void handle(HttpExchange exchange) throws IOException {
    SessionPrincipal principal = sessions.find(ConsoleIo.cookie(exchange, "eslar_session"));
    if (oidc.linked() && (principal == null || !principal.admin())) {
      ConsoleIo.send(exchange, 403, "application/json; charset=utf-8", ConsoleIo.jsonError("admin role required"));
      return;
    }
    SourceCatalog sources = new SourceCatalog();
    SourceCatalog.registerStandard(sources);
    AdapterCatalog adapters = new AdapterCatalog();
    AdapterCatalog.registerStandard(adapters);
    Map<String, String> body = new LinkedHashMap<>();
    body.put("provider", oidc.name());
    body.put("linked", Boolean.toString(oidc.linked()));
    body.put("neuro", flags.getOrDefault("neuro", ""));
    body.put("sources", String.join(", ", sources.names()));
    body.put("adapters", String.join(", ", adapters.names()));
    body.put("oidc", oidc.linked() ? "okta" : "unlinked");
    body.put("bastion", ListenProbe.report(flags.get("bastion-listen")));
    body.put("cluster", ClusterProbe.report());
    body.put("log", flags.getOrDefault("log", ""));
    body.put("neuro-root", flags.getOrDefault("neuro-root", ""));
    body.put("align-weights", flags.getOrDefault("align-weights", ""));
    body.put("learn-db", flags.getOrDefault("learn-db", ""));
    ConsoleIo.send(exchange, 200, "application/json; charset=utf-8", ConsoleIo.json(body));
  }
}
