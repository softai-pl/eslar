package pl.softai.eslar.learn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/** Composite (GoF): concatenate documentation files from one directory. */
public final class DirectoryManual implements ManualSource {
  private final String system;
  private final Path directory;

  public DirectoryManual(String system, Path directory) {
    this.system = system;
    this.directory = directory;
  }

  @Override
  public Manual read() {
    StringBuilder text = new StringBuilder();
    try (Stream<Path> files = Files.walk(directory)) {
      files.filter(Files::isRegularFile)
          .filter(path -> {
            String name = path.getFileName().toString().toLowerCase();
            return name.endsWith(".md") || name.endsWith(".txt") || name.endsWith(".html");
          })
          .sorted()
          .forEach(path -> {
            try {
              text.append(Files.readString(path, StandardCharsets.UTF_8)).append('\n');
            } catch (IOException failed) {
              throw new IllegalStateException("manual failed: " + path, failed);
            }
          });
    } catch (IOException failed) {
      throw new IllegalStateException("manual directory failed: " + directory, failed);
    }
    return new Manual(system, text.toString(), Names.documented(system, text.toString()));
  }
}
