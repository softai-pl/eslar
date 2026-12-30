package pl.softai.eslar.bastion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.apache.sshd.server.SshServer;
import org.apache.sshd.server.keyprovider.SimpleGeneratorHostKeyProvider;

/** Loopback SSH bastion. Records each accepted password login in the MFA audit log. */
public final class BastionServer implements AutoCloseable {
  private final SshServer server;
  private final MfaAuditLog audit;
  private final String listen;

  public BastionServer(String listen, String user, String password, MfaAuditLog audit) throws IOException {
    HostPort bind = HostPort.parse(listen);
    this.audit = audit;
    Path key = Files.createTempFile("eslar-bastion-", ".key");
    key.toFile().deleteOnExit();
    this.server = SshServer.setUpDefaultServer();
    this.server.setHost(bind.host());
    this.server.setPort(bind.port());
    this.server.setKeyPairProvider(new SimpleGeneratorHostKeyProvider(key));
    this.server.setPasswordAuthenticator((username, secret, session) -> {
      boolean accepted = user.equals(username) && password.equals(secret);
      if (accepted) {
        audit.record(username, "login");
      } else {
        audit.record(username, "denied");
      }
      return accepted;
    });
    this.server.start();
    this.listen = bind.host() + ":" + this.server.getPort();
  }

  public String listen() {
    return listen;
  }

  public int port() {
    return server.getPort();
  }

  public MfaAuditLog audit() {
    return audit;
  }

  @Override
  public void close() {
    try {
      server.stop(true);
    } catch (IOException ignored) {
      // The listener is already gone; close() still has to finish.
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
        throw new IllegalArgumentException("bastion listens on loopback only");
      }
      return new HostPort(host, Integer.parseInt(listen.substring(split + 1)));
    }
  }
}
