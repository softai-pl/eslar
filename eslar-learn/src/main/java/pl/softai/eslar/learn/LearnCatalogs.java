package pl.softai.eslar.learn;

import java.nio.file.Path;
import java.util.Map;

/** Factory Method: open the local SQLite ledger from the supplied paths. */
public final class LearnCatalogs {
  private LearnCatalogs() {}

  public static Path path(Map<String, String> flags) {
    String named = flags.get("learn-db");
    if (named != null && !named.isBlank()) {
      return Path.of(named);
    }
    String teachOut = flags.get("teach-out");
    if (teachOut != null && !teachOut.isBlank()) {
      Path store = Path.of(teachOut);
      Path parent = store.getParent();
      return parent == null ? Path.of("learn.sqlite") : parent.resolve("learn.sqlite");
    }
    String root = flags.get("neuro-root");
    if (root != null && !root.isBlank()) {
      return Path.of(root).resolve("var").resolve("learn.sqlite");
    }
    return null;
  }

  public static LearnCatalog open(Map<String, String> flags) {
    Path path = path(flags);
    return path == null ? null : new SqliteLearnCatalog(path);
  }
}
