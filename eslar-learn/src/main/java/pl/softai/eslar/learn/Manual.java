package pl.softai.eslar.learn;

import java.util.List;

/** Documentation of one analyzed system. */
public record Manual(String system, String text, List<String> components) {
  public Manual {
    if (system == null || system.isBlank()) {
      throw new IllegalArgumentException("system is required");
    }
    text = text == null ? "" : text;
    components = components == null ? List.of() : List.copyOf(components);
  }

  public boolean missing() {
    return text.isBlank();
  }
}
