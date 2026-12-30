package pl.softai.eslar.bastion;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MfaAuditLogTest {
  @Test
  void recordsPrincipalAndAction() {
    MfaAuditLog log = new MfaAuditLog();
    log.record("ada", "login");
    assertEquals(java.util.List.of("ada login"), log.entries());
  }
}
