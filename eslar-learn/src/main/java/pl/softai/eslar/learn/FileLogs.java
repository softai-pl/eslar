package pl.softai.eslar.learn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FileLogs implements LogSource {
  private final String system;
  private final Path path;

  public FileLogs(String system, Path path) {
    this.system = system;
    this.path = path;
  }

  @Override
  public LogBook read() {
    try {
      String text = Files.readString(path, StandardCharsets.UTF_8);
      return new LogBook(system, text, Names.of(text));
    } catch (IOException failed) {
      throw new IllegalStateException("logs failed: " + path + " " + failed.getMessage(), failed);
    }
  }
}
