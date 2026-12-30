package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;

/** Operator-facing result of one documentation alignment. */
public record AlignmentReport(float score, List<Finding> findings, List<TicketDraft> tickets) {
  public AlignmentReport {
    findings = findings == null ? List.of() : List.copyOf(findings);
    tickets = tickets == null ? List.of() : List.copyOf(tickets);
  }

  public List<String> lines() {
    List<String> lines = new ArrayList<>();
    lines.add("score: " + score);
    for (Finding finding : findings) {
      lines.add(finding.line());
      if (!finding.suggestion().isBlank()) {
        lines.add("suggest: " + finding.suggestion());
      }
    }
    for (TicketDraft ticket : tickets) {
      lines.add(ticket.line());
    }
    return lines;
  }
}
