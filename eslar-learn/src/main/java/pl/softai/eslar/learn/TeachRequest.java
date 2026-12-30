package pl.softai.eslar.learn;

import java.util.List;

/** What the operator and the gap report hand to a teacher. */
public record TeachRequest(String system, String docs, String logs, List<Finding> findings, String note, Float label) {
  public TeachRequest {
    if (system == null || system.isBlank()) {
      throw new IllegalArgumentException("system is required");
    }
    docs = docs == null ? "" : docs;
    logs = logs == null ? "" : logs;
    findings = findings == null ? List.of() : List.copyOf(findings);
    note = note == null ? "" : note;
  }

  public String prompt() {
    StringBuilder text = new StringBuilder();
    text.append("System: ").append(system).append('\n');
    text.append("Documentation:\n").append(docs).append('\n');
    text.append("Logs:\n").append(logs).append('\n');
    text.append("Gaps:\n");
    for (Finding finding : findings) {
      text.append(finding.line()).append('\n');
    }
    text.append("Operator note:\n").append(note).append('\n');
    text.append("Reply with two lines only:\nlabel: <0..1>\nsupplement: <documentation the logs are missing>\n");
    return text.toString();
  }
}
