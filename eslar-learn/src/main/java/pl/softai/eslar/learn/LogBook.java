package pl.softai.eslar.learn;

import java.util.List;

/** Observed log text of one analyzed system. */
public record LogBook(String system, String text, List<String> components) {
  public LogBook {
    if (system == null || system.isBlank()) {
      throw new IllegalArgumentException("system is required");
    }
    text = text == null ? "" : text;
    components = components == null ? List.of() : List.copyOf(components);
  }
}
