package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;

final class AlignAgentNote {
  private AlignAgentNote() {}

  static String of(String role, List<Finding> findings, String kind, String empty) {
    List<String> subjects = new ArrayList<>();
    for (Finding finding : findings) {
      if (kind.equals(finding.kind())) {
        subjects.add(finding.subject());
      }
    }
    if (subjects.isEmpty()) {
      return role + ": " + empty;
    }
    return role + ": " + String.join(", ", subjects);
  }
}
