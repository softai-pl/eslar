package pl.softai.eslar.brain;

import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Operator entry: start or attach eslar-neuro, then print Consensus notes. */
public final class ReviewMain {
  private ReviewMain() {}

  public static void main(String[] args) {
    Map<String, String> flags = parse(args);
    try (NeuroSession session = session(flags, required(flags, "neuro"))) {
      for (String note : review(flags, session)) {
        System.out.println(note);
      }
    }
  }

  public static List<String> review(Map<String, String> flags, NeuroSession session) {
    EventSource events = EventSources.open(flags);
    ReviewSink sink = ReviewSinks.open(flags);
    return sink.publish(new ReviewRun().execute(events, session));
  }

  public static NeuroSession session(Map<String, String> flags, String neuro) {
    String root = flags.get("neuro-root");
    if (root == null || root.isBlank()) {
      return new AttachedNeuro(neuro);
    }
    String python = flags.getOrDefault("python", "python3");
    String weights = flags.get("weights");
    return new SpawnedNeuro(python, Path.of(root), neuro, weights == null || weights.isBlank() ? null : Path.of(weights));
  }

  public static Map<String, String> parse(String[] args) {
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

  public static String required(Map<String, String> flags, String key) {
    String value = flags.get(key);
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("missing --" + key);
    }
    return value;
  }
}
