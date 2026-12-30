package pl.softai.eslar.learn;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/** Factory Method: --log file or directory. */
public final class LogSources {
  private LogSources() {}

  public static LogSource open(Map<String, String> flags, String system) {
    String log = flags.get("log");
    if (log == null || log.isBlank()) {
      throw new IllegalArgumentException("missing --log");
    }
    Path path = Path.of(log);
    if (Files.isDirectory(path)) {
      return new DirectoryLogs(system, path);
    }
    return new FileLogs(system, path);
  }
}
