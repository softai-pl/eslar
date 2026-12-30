package pl.softai.eslar.learn;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Appends one lesson as a training row: label, documentation, logs. */
public final class LessonStore {
  private LessonStore() {}

  public static void append(Path path, Manual manual, LogBook logs, Lesson lesson) {
    String docs = (manual.text() + "\n" + lesson.supplement()).replace('\t', ' ').replace('\n', ' ');
    String body = logs.text().replace('\t', ' ').replace('\n', ' ');
    String row = lesson.label() + "\t" + docs + "\t" + body + "\n";
    try {
      Path parent = path.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      Files.writeString(path, row, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    } catch (IOException failed) {
      throw new IllegalStateException("lesson store failed: " + path, failed);
    }
  }
}
