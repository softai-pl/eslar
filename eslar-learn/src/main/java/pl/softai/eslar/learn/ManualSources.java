package pl.softai.eslar.learn;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Factory Method: --docs file or directory, otherwise the catalog signature, otherwise missing. */
public final class ManualSources {
  private ManualSources() {}

  public static ManualSource open(Map<String, String> flags, String system) {
    String docs = flags.get("docs");
    if (docs != null && !docs.isBlank()) {
      Path path = Path.of(docs);
      if (Files.isDirectory(path)) {
        return new DirectoryManual(system, path);
      }
      return new FileManual(system, path);
    }
    if (system != null && !system.isBlank()) {
      return new CatalogManual(system);
    }
    return new MissingManual("unknown");
  }
}
