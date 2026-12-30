package pl.softai.eslar.learn;

/** The operator's own note is the lesson. No model is called. */
public final class OperatorTeacher implements LessonTeacher {
  @Override
  public String name() {
    return "operator";
  }

  @Override
  public Lesson teach(TeachRequest request) {
    return LessonText.parse(name(), request, "supplement: " + request.note());
  }
}
