package pl.softai.eslar.brain;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import pl.softai.eslar.common.CanonicalEvent;

/** Reads a local process stream file as a stdout canonical event. */
public final class FileEventSource implements EventSource {
  private final Path path;

  public FileEventSource(Path path) {
    if (path == null) {
      throw new IllegalArgumentException("path is required");
    }
    this.path = path;
  }

  @Override
  public CanonicalEvent read() {
    try {
      return new CanonicalEvent("stdout", Files.readAllBytes(path));
    } catch (IOException failed) {
      throw new IllegalStateException("event file failed: " + path + " " + failed.getMessage(), failed);
    }
  }
}
