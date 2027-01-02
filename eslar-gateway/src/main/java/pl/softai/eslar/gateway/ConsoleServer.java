package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.Map;
import java.util.Set;
import pl.softai.eslar.brain.NeuroSession;

/** Facade (GoF): loopback HTTP console over ReviewMain and Okta login. */
public final class ConsoleServer implements AutoCloseable {
  private static final Set<String> PUBLIC = Set.of(
      "/login", "/login/start", "/callback", "/console.css", "/console.js", "/api/session");

  private final HttpServer server;
  private final OidcProvider oidc;

  public ConsoleServer(String listen, Map<String, String> flags, NeuroSession session) throws IOException {
    this(listen, flags, session, OidcProviders.open(flags));
  }

  public ConsoleServer(String listen, Map<String, String> flags, NeuroSession session, OidcProvider oidc)
      throws IOException {
    HostPort bind = HostPort.parse(listen);
    this.oidc = oidc;
    this.server = HttpServer.create(new InetSocketAddress(bind.host(), bind.port()), 0);
    ReviewBoard board = new ReviewBoard();
    SessionStore sessions = new SessionStore();
    SocialIdpCatalog idps = SocialIdpCatalog.standard();
    ConsoleCatalog catalog = new ConsoleCatalog();
    catalog.add(new PageHandler());
    catalog.add(new LoginHandler());
    catalog.add(new AdminPageHandler());
    catalog.add(new AssetHandler("/console.css", "/console/console.css", "text/css; charset=utf-8"));
    catalog.add(new AssetHandler("/console.js", "/console/console.js", "text/javascript; charset=utf-8"));
    catalog.add(new BoardHandler(board));
    catalog.add(new ReviewHandler(flags, session, board));
    catalog.add(new CatalogHandler());
    catalog.add(new AdminHandler(flags, oidc, sessions));
    catalog.add(new AlignHandler(flags));
    catalog.add(new TeachHandler(flags));
    catalog.add(new LessonsHandler(flags));
    catalog.add(new SessionHandler(oidc, sessions));
    catalog.add(new LoginStartHandler(oidc, sessions, idps, flags));
    catalog.add(new CallbackHandler(oidc, sessions));
    catalog.add(new LogoutHandler(sessions));
    server.createContext("/", exchange -> {
      String path = exchange.getRequestURI().getPath();
      if (oidc.linked() && !PUBLIC.contains(path)) {
        SessionPrincipal principal = sessions.find(ConsoleIo.cookie(exchange, "eslar_session"));
        if (principal == null) {
          if (path.startsWith("/api/")) {
            ConsoleIo.send(exchange, 401, "application/json; charset=utf-8", ConsoleIo.jsonError("login required"));
          } else {
            ConsoleIo.redirect(exchange, "/login");
          }
          return;
        }
      }
      if (oidc.linked() && "/".equals(path) && sessions.find(ConsoleIo.cookie(exchange, "eslar_session")) == null) {
        ConsoleIo.redirect(exchange, "/login");
        return;
      }
      ConsoleHandler handler = catalog.find(path);
      if (handler == null) {
        ConsoleIo.send(exchange, 404, "text/plain; charset=utf-8", "unknown path");
        return;
      }
      handler.handle(exchange);
    });
    server.start();
  }

  public int port() {
    return server.getAddress().getPort();
  }

  public OidcProvider oidc() {
    return oidc;
  }

  @Override
  public void close() {
    server.stop(0);
    if (oidc instanceof AutoCloseable closeable) {
      try {
        closeable.close();
      } catch (Exception ignored) {
        // loopback issuer already stopped with the console
      }
    }
  }

  record HostPort(String host, int port) {
    static HostPort parse(String listen) {
      if (listen == null || listen.isBlank()) {
        throw new IllegalArgumentException("listen address is required");
      }
      int split = listen.lastIndexOf(':');
      if (split < 1 || split == listen.length() - 1) {
        throw new IllegalArgumentException("listen must be host:port");
      }
      String host = listen.substring(0, split);
      if (!"127.0.0.1".equals(host) && !"localhost".equals(host)) {
        throw new IllegalArgumentException("console listens on loopback only");
      }
      return new HostPort(host, Integer.parseInt(listen.substring(split + 1)));
    }
  }
}
