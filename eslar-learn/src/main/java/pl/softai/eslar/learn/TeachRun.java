package pl.softai.eslar.learn;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Command (GoF): gap report plus operator note -> teacher lesson -> training row. */
public final class TeachRun {
  public List<String> execute(
      LessonTeacher teacher,
      Manual manual,
      LogBook logs,
      AlignmentReport report,
      String note,
      Float label,
      Path store,
      LearnCatalog catalog) {
    TeachRequest request = new TeachRequest(
        manual.system(), manual.text(), logs.text(), report.findings(), note, label);
    Lesson lesson = teacher.teach(request);
    List<String> lines = new ArrayList<>();
    lines.add(lesson.line());
    lines.add("supplement: " + lesson.supplement());
    if (store != null) {
      LessonStore.append(store, manual, logs, lesson);
      lines.add("taught: " + store);
    }
    if (catalog != null) {
      catalog.recordLesson(manual.system(), manual, logs, lesson);
      lines.add("catalog: lesson stored");
    }
    return lines;
  }
}
