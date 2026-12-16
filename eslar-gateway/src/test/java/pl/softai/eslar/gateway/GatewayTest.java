package pl.softai.eslar.gateway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class GatewayTest {
  @Test
  void webhookRouteIsRegistered() {
    RouteCatalog catalog = new RouteCatalog();
    RouteCatalog.registerStandard(catalog);
    Route route = catalog.find("/webhook");
    assertNotNull(route);
    assertEquals("webhook", route.name());
  }

  @Test
  void oidcProviderIsNotLinked() {
    IllegalStateException error = assertThrows(IllegalStateException.class, new UnlinkedOidc()::authenticate);
    assertEquals("oidc provider is not linked", error.getMessage());
  }

  @Test
  void moduleDoesNotDependOnSpring() throws Exception {
    String pom = Files.readString(Path.of("pom.xml"));
    assertFalse(pom.contains("springframework"));
  }
}
