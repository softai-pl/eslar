package pl.softai.eslar.ingestion;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SourceCatalogTest {
  @Test
  void loopbackReturnsTheSameBytes() {
    SourceCatalog catalog = new SourceCatalog();
    SourceCatalog.registerStandard(catalog);
    byte[] raw = {4, 5, 6};
    TelemetrySource source = catalog.create("loopback");
    assertNotNull(source);
    assertArrayEquals(raw, source.read(raw).body());
    assertEquals("loopback", source.read(raw).source());
  }

  @Test
  void otlpIsRegisteredAndDoesNotConnect() {
    SourceCatalog catalog = new SourceCatalog();
    SourceCatalog.registerStandard(catalog);
    TelemetrySource otlp = catalog.create("otlp");
    assertNotNull(otlp);
    IllegalStateException error = assertThrows(IllegalStateException.class, () -> otlp.read(new byte[] {1}));
    assertEquals("otlp sdk is not linked", error.getMessage());
  }
}
