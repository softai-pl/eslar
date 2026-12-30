package pl.softai.eslar.learn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** Reads one documentation file. */
public final class FileManual implements ManualSource {
  private final String system;
  private final Path path;

  public FileManual(String system, Path path) {
    this.system = system;
    this.path = path;
  }

  @Override
  public Manual read() {
    try {
      String text = Files.readString(path, StandardCharsets.UTF_8);
      return new Manual(system, text, Names.documented(system, text));
    } catch (IOException failed) {
      throw new IllegalStateException("manual failed: " + path + " " + failed.getMessage(), failed);
    }
  }
}
