package pl.softai.eslar.bastion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class MfaAuditLogTest {
  @Test
  void recordsPrincipalAndAction() {
    MfaAuditLog log = new MfaAuditLog();
    log.record("ada", "login");
    assertEquals(java.util.List.of("ada login"), log.entries());
  }

  @Test
  void moduleDoesNotBindASocket() throws Exception {
    String source = Files.readString(Path.of("src", "main", "java", "pl", "softai", "eslar", "bastion", "MfaAuditLog.java"));
    assertFalse(source.contains("ServerSocket"));
    assertFalse(source.contains("mina"));
  }
}
