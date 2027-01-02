package pl.softai.eslar.learn;

import java.util.List;

/** Repository: lessons from teachers and checkpoints from the neuro head. */
public interface LearnCatalog {
  void recordLesson(String system, Manual manual, LogBook logs, Lesson lesson);

  void recordCheckpoint(String system, String weights, Float score, String lessons);

  List<String> recentLessons(int limit);
}
