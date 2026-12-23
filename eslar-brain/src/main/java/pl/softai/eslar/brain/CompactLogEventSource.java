package pl.softai.eslar.brain;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import pl.softai.eslar.common.CanonicalEvent;

/** Reads the last usable compact log line from this node as a stdout event. */
public final class CompactLogEventSource implements EventSource {
  private final Path path;

  public CompactLogEventSource(Path path) {
    if (path == null) {
      throw new IllegalArgumentException("path is required");
    }
    this.path = path;
  }

  @Override
  public CanonicalEvent read() {
    try {
      String chosen = null;
      for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
        String document = documentOf(line);
        if (document != null) {
          chosen = document;
        }
      }
      if (chosen == null) {
        throw new IllegalStateException("compact log produced no usable message: " + path);
      }
      return new CanonicalEvent("stdout", chosen.getBytes(StandardCharsets.UTF_8));
    } catch (IOException failed) {
      throw new IllegalStateException("compact log failed: " + path + " " + failed.getMessage(), failed);
    }
  }

  static String documentOf(String line) {
    if (line == null) {
      return null;
    }
    String text = line.trim();
    if (text.isEmpty() || text.startsWith("Timestamp") || text.contains("<private>")) {
      return null;
    }
    String[] parts = text.split(" ", 5);
    if (parts.length == 5 && isKind(parts[2])) {
      String message = parts[4].trim();
      if (message.length() < 8) {
        return null;
      }
      return parts[2] + " " + message;
    }
    return text.length() < 8 ? null : "Df " + text;
  }

  private static boolean isKind(String kind) {
    return "Df".equals(kind)
        || "E".equals(kind)
        || "F".equals(kind)
        || "A".equals(kind)
        || "I".equals(kind)
        || "C".equals(kind);
  }
}
