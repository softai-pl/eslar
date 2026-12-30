package pl.softai.eslar.learn;

/** One teaching example: operator note plus the documentation supplement that neuro should learn. */
public record Lesson(String teacher, String note, String supplement, float label) {
  public Lesson {
    if (teacher == null || teacher.isBlank()) {
      throw new IllegalArgumentException("teacher is required");
    }
    note = note == null ? "" : note;
    supplement = supplement == null ? "" : supplement;
    if (label < 0f || label > 1f) {
      throw new IllegalArgumentException("label must be between 0 and 1");
    }
  }

  public String line() {
    return "lesson: " + teacher + " label " + label;
  }
}
