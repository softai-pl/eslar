package pl.softai.eslar.common;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class CanonicalEventTest {
  @Test
  void keepsSourceAndBody() {
    byte[] body = {1, 2, 3};
    CanonicalEvent event = new CanonicalEvent("loopback", body);
    body[0] = 9;
    assertEquals("loopback", event.source());
    assertArrayEquals(new byte[] {1, 2, 3}, event.body());
  }

  @Test
  void rejectsAnEmptySource() {
    assertThrows(IllegalArgumentException.class, () -> new CanonicalEvent("", new byte[0]));
  }

  @Test
  void schemaIsCheckedInAndProtocIsNotInvoked() throws Exception {
    String proto = Files.readString(Path.of("..", "eslar-proto", "src", "main", "proto", "canonical_event.proto"));
    String reactor = Files.readString(Path.of("..", "pom.xml"));
    assertFalse(proto.isBlank());
    assertFalse(reactor.contains("protoc"));
    assertEquals(true, proto.contains("string source = 1"));
    assertEquals(true, proto.contains("bytes body = 2"));
  }
}
