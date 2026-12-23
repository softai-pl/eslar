package pl.softai.eslar.brain;

import java.nio.file.Path;
import java.util.Map;
import pl.softai.eslar.common.LinkTarget;

/** Factory Method: CLI flags select one EventSource strategy. */
public final class EventSources {
  private EventSources() {}

  public static EventSource open(Map<String, String> flags) {
    String log = flags.get("log");
    if (log != null && !log.isBlank()) {
      return new CompactLogEventSource(Path.of(log));
    }
    String file = flags.get("file");
    if (file != null && !file.isBlank()) {
      return new FileEventSource(Path.of(file));
    }
    String source = required(flags, "source");
    String url = required(flags, "url");
    return new LiveEventSource(source, LinkTarget.http(url, flags.getOrDefault("token", "")), flags.getOrDefault("key", ""));
  }

  private static String required(Map<String, String> flags, String key) {
    String value = flags.get(key);
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("missing --" + key);
    }
    return value;
  }
}
