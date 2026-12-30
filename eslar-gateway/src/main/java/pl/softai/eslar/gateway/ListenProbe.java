package pl.softai.eslar.gateway;

import java.net.InetSocketAddress;
import java.net.Socket;

/** TCP probe for a loopback listen address. */
final class ListenProbe {
  private ListenProbe() {}

  static String report(String listen) {
    if (listen == null || listen.isBlank()) {
      return "not listening";
    }
    int split = listen.lastIndexOf(':');
    if (split < 1 || split == listen.length() - 1) {
      return "not listening";
    }
    String host = listen.substring(0, split);
    int port = Integer.parseInt(listen.substring(split + 1));
    try (Socket socket = new Socket()) {
      socket.connect(new InetSocketAddress(host, port), 200);
      return listen;
    } catch (Exception ignored) {
      return "not listening";
    }
  }
}
