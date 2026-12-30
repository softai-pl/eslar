package pl.softai.eslar.learn;

/** One mismatch between logs and documentation. */
public record Finding(String kind, String subject, String evidence, String suggestion) {
  public Finding {
    if (kind == null || kind.isBlank() || subject == null || subject.isBlank()) {
      throw new IllegalArgumentException("finding kind and subject are required");
    }
    evidence = evidence == null ? "" : evidence;
    suggestion = suggestion == null ? "" : suggestion;
  }

  public String line() {
    return "finding: " + kind + " " + subject;
  }
}
