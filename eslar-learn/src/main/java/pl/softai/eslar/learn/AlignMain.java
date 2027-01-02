package pl.softai.eslar.learn;

import java.util.LinkedHashMap;
import java.util.Map;

/** Operator entry: compare one system's logs with its documentation and draft ITSM tickets. */
public final class AlignMain {
  private AlignMain() {}

  public static void main(String[] args) {
    Map<String, String> flags = parse(args);
    String note = flags.get("note");
    String teacher = flags.get("teacher");
    java.util.List<String> lines = (note != null && !note.isBlank()) || (teacher != null && !teacher.isBlank())
        ? LearnLoop.teach(flags)
        : LearnLoop.observe(flags);
    for (String line : lines) {
      System.out.println(line);
    }
  }

  public static AlignmentReport align(Map<String, String> flags) {
    String system = flags.getOrDefault("system", "system");
    return new AlignRun(AlignScorers.open(flags))
        .execute(ManualSources.open(flags, system), LogSources.open(flags, system), flags.get("itsm"));
  }

  public static java.util.List<String> teach(Map<String, String> flags, AlignmentReport report) {
    String note = flags.get("note");
    String teacherName = flags.get("teacher");
    if ((note == null || note.isBlank()) && (teacherName == null || teacherName.isBlank())) {
      return java.util.List.of();
    }
    String system = flags.getOrDefault("system", "system");
    Manual manual = ManualSources.open(flags, system).read();
    LogBook logs = LogSources.open(flags, system).read();
    TeacherCatalog catalog = new TeacherCatalog();
    TeacherCatalog.registerStandard(catalog);
    LessonTeacher teacher = catalog.open(teacherName == null || teacherName.isBlank() ? "operator" : teacherName, flags);
    Float label = flags.get("label") == null || flags.get("label").isBlank() ? null : Float.parseFloat(flags.get("label"));
    java.nio.file.Path store = flags.get("teach-out") == null || flags.get("teach-out").isBlank()
        ? null
        : java.nio.file.Path.of(flags.get("teach-out"));
    return new TeachRun().execute(teacher, manual, logs, report, note, label, store, LearnCatalogs.open(flags));
  }

  static Map<String, String> parse(String[] args) {
    Map<String, String> flags = new LinkedHashMap<>();
    for (int i = 0; i < args.length; i++) {
      String token = args[i];
      if (!token.startsWith("--") || token.length() < 3) {
        throw new IllegalArgumentException("unexpected argument " + token);
      }
      if (i + 1 >= args.length || args[i + 1].startsWith("--")) {
        throw new IllegalArgumentException("flag " + token + " needs a value");
      }
      flags.put(token.substring(2), args[++i]);
    }
    return flags;
  }
}
