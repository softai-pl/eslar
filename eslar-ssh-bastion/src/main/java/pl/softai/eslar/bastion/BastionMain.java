package pl.softai.eslar.bastion;

import java.util.LinkedHashMap;
import java.util.Map;

/** Operator entry: serve the loopback SSH bastion. */
public final class BastionMain {
  private BastionMain() {}

  public static void main(String[] args) throws Exception {
    Map<String, String> flags = parse(args);
    String listen = flags.getOrDefault("listen", "127.0.0.1:2222");
    String user = flags.getOrDefault("bastion-user", "eslar");
    String password = flags.getOrDefault("bastion-password", "loopback");
    try (BastionServer bastion = new BastionServer(listen, user, password, new MfaAuditLog())) {
      System.out.println("bastion: " + bastion.listen());
      Thread.currentThread().join();
    }
  }

  static Map<String, String> parse(String[] args) {
    Map<String, String> flags = new LinkedHashMap<>();
    for (int i = 0; i < args.length; i++) {
      String token = args[i];
      if (!token.startsWith("--") || token.length() < 3) {
        throw new IllegalArgumentException("unexpected argument " + token);
      }
      if (i + 1 >= args.length) {
        throw new IllegalArgumentException("flag " + token + " needs a value");
      }
      flags.put(token.substring(2), args[++i]);
    }
    return flags;
  }
}
