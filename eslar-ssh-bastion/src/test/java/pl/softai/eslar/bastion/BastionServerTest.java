package pl.softai.eslar.bastion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.Socket;
import org.apache.sshd.client.SshClient;
import org.apache.sshd.client.session.ClientSession;
import org.junit.jupiter.api.Test;

class BastionServerTest {
  @Test
  void loopbackLoginIsAudited() throws Exception {
    MfaAuditLog audit = new MfaAuditLog();
    try (BastionServer bastion = new BastionServer("127.0.0.1:0", "eslar", "loopback", audit);
        SshClient client = SshClient.setUpDefaultClient()) {
      client.start();
      try (ClientSession session = client.connect("eslar", "127.0.0.1", bastion.port())
          .verify(5000)
          .getSession()) {
        session.addPasswordIdentity("loopback");
        session.auth().verify(5000);
        assertTrue(session.isAuthenticated());
      }
      try (Socket socket = new Socket("127.0.0.1", bastion.port())) {
        assertTrue(socket.isConnected());
      }
    }
    assertEquals(java.util.List.of("eslar login"), audit.entries());
  }
}
