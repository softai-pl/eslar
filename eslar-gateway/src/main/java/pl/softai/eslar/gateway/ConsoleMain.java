package pl.softai.eslar.gateway;

import java.util.Map;
import pl.softai.eslar.brain.NeuroSession;
import pl.softai.eslar.brain.ReviewMain;

/** Operator entry: serve the local ESLAR console on loopback. */
public final class ConsoleMain {
  private ConsoleMain() {}

  public static void main(String[] args) throws Exception {
    Map<String, String> flags = ReviewMain.parse(args);
    String listen = flags.getOrDefault("listen", "127.0.0.1:8088");
    String neuro = ReviewMain.required(flags, "neuro");
    OidcProvider oidc = OidcProviders.open(flags);
    try (NeuroSession session = ReviewMain.session(flags, neuro);
        ConsoleServer console = new ConsoleServer(listen, flags, session, oidc)) {
      System.out.println("console: http://127.0.0.1:" + console.port());
      System.out.println("oidc: " + oidc.name());
      Thread.currentThread().join();
    }
  }
}
