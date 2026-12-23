package pl.softai.eslar.brain;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import pl.softai.eslar.common.LinkTarget;

/** Operator entry: start or attach eslar-neuro, then print Consensus notes. */
public final class ReviewMain {
  private ReviewMain() {}

  public static void main(String[] args) {
    Map<String, String> flags = parse(args);
    String neuro = required(flags, "neuro");
    EventSource events = events(flags);
    try (NeuroSession session = session(flags, neuro)) {
      List<String> notes = new ReviewRun().execute(events, session);
      for (String note : notes) {
        System.out.println(note);
      }
    }
  }

  static EventSource events(Map<String, String> flags) {
    String file = flags.get("file");
    if (file != null && !file.isBlank()) {
      return new FileEventSource(Path.of(file));
    }
    String source = required(flags, "source");
    String url = required(flags, "url");
    return new LiveEventSource(source, LinkTarget.http(url, flags.getOrDefault("token", "")), flags.getOrDefault("key", ""));
  }

  static NeuroSession session(Map<String, String> flags, String neuro) {
    String root = flags.get("neuro-root");
    if (root == null || root.isBlank()) {
      return new AttachedNeuro(neuro);
    }
    String python = flags.getOrDefault("python", "python3");
    String weights = flags.get("weights");
    return new SpawnedNeuro(python, Path.of(root), neuro, weights == null || weights.isBlank() ? null : Path.of(weights));
  }

  private static Map<String, String> parse(String[] args) {
    Map<String, String> flags = new LinkedHashMap<>();
    for (int i = 0; i < args.length; i++) {
      String token = args[i];
      if (!token.startsWith("--") || token.length() < 3) {
        throw new IllegalArgumentException("unexpected argument " + token);
      }
      if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
        throw new IllegalArgumentException("flag " + token + " needs a value");
      }
      flags.put(token.substring(2), args[++i]);
    }
    return flags;
  }

  private static String required(Map<String, String> flags, String key) {
    String value = flags.get(key);
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("missing --" + key);
    }
    return value;
  }
}
