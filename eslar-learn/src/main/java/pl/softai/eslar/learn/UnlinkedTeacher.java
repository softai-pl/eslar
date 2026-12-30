package pl.softai.eslar.learn;

/** Null Object: the provider is registered, and the operator has not supplied its URL or key. */
public final class UnlinkedTeacher implements LessonTeacher {
  private final String name;

  public UnlinkedTeacher(String name) {
    this.name = name;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  public Lesson teach(TeachRequest request) {
    String supplement = request.note().isBlank()
        ? name + " is registered and not linked"
        : request.note();
    return new Lesson(name, request.note(), supplement, request.label() == null ? 0.5f : request.label());
  }
}
