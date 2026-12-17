package pl.softai.eslar.connectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class AdapterCatalogTest {
  @Test
  void loopbackReturnsTheMarker() {
    AdapterCatalog catalog = new AdapterCatalog();
    AdapterCatalog.registerStandard(catalog);
    ItsmAdapter adapter = catalog.create("loopback");
    assertNotNull(adapter);
    assertEquals("incident-7", adapter.sync("incident-7"));
  }

  @ParameterizedTest
  @MethodSource("documents")
  void recordedDocumentBecomesTheMarker(String name, String document, String expected) {
    AdapterCatalog catalog = new AdapterCatalog();
    AdapterCatalog.registerStandard(catalog);
    ItsmAdapter adapter = catalog.create(name);
    assertNotNull(adapter);
    assertEquals(expected, adapter.sync(document));
  }

  @ParameterizedTest
  @MethodSource("names")
  void documentWithoutTheIdentifierIsRefused(String name) {
    AdapterCatalog catalog = new AdapterCatalog();
    AdapterCatalog.registerStandard(catalog);
    ItsmAdapter adapter = catalog.create(name);
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> adapter.sync("{}"));
    assertEquals(name + " record does not match the canonical contract", error.getMessage());
  }

  static Stream<String> names() {
    return Stream.of(
        "jira", "confluence", "servicenow", "redmine", "manageengine", "github", "gitlab", "bitbucket");
  }

  static Stream<Arguments> documents() {
    return Stream.of(
        Arguments.of("jira", "{\"key\":\"ES-1\"}", "ES-1"),
        Arguments.of("confluence", "{\"id\":\"123\"}", "123"),
        Arguments.of("servicenow", "{\"result\":{\"number\":\"INC0010001\"}}", "INC0010001"),
        Arguments.of("redmine", "{\"issue\":{\"id\":7}}", "7"),
        Arguments.of("manageengine", "{\"request\":{\"id\":\"42\"}}", "42"),
        Arguments.of("github", "{\"number\":12}", "12"),
        Arguments.of("gitlab", "{\"iid\":4}", "4"),
        Arguments.of("bitbucket", "{\"id\":9}", "9"));
  }
}
