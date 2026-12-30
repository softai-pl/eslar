package pl.softai.eslar.learn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

/** Composite (GoF): concatenate log files from one directory. */
public final class DirectoryLogs implements LogSource {
  private final String system;
  private final Path directory;

  public DirectoryLogs(String system, Path directory) {
    this.system = system;
    this.directory = directory;
  }

  @Override
  public LogBook read() {
    StringBuilder text = new StringBuilder();
    try (Stream<Path> files = Files.walk(directory)) {
      files.filter(Files::isRegularFile).sorted().forEach(path -> {
        try {
          text.append(Files.readString(path, StandardCharsets.UTF_8)).append('\n');
        } catch (IOException failed) {
          throw new IllegalStateException("logs failed: " + path, failed);
        }
      });
    } catch (IOException failed) {
      throw new IllegalStateException("log directory failed: " + directory, failed);
    }
    return new LogBook(system, text.toString(), Names.of(text.toString()));
  }
}
