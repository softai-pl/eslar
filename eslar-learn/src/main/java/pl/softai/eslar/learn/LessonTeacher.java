package pl.softai.eslar.learn;

/** Strategy (GoF): one teacher turns a gap report and an operator note into a lesson. */
public interface LessonTeacher {
  String name();

  Lesson teach(TeachRequest request);
}
