package pl.softai.eslar.connectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class AdapterCatalogTest {
  @Test
  void loopbackReturnsTheMarker() {
    AdapterCatalog catalog = new AdapterCatalog();
    AdapterCatalog.registerStandard(catalog);
    ItsmAdapter adapter = catalog.create("loopback");
    assertNotNull(adapter);
    assertEquals("incident-7", adapter.sync("incident-7"));
  }

  @Test
  void jiraIsRegisteredAndDoesNotConnect() {
    AdapterCatalog catalog = new AdapterCatalog();
    AdapterCatalog.registerStandard(catalog);
    ItsmAdapter jira = catalog.create("jira");
    assertNotNull(jira);
    IllegalStateException error = assertThrows(IllegalStateException.class, () -> jira.sync("incident-7"));
    assertEquals("jira sdk is not linked", error.getMessage());
  }
}
