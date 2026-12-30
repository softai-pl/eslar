package pl.softai.eslar.learn;

import java.util.List;

public final class ReviewerAlignAgent implements AlignAgent {
  @Override
  public String role() {
    return "reviewer";
  }

  @Override
  public String note(Manual manual, LogBook logs, List<Finding> findings) {
    if (manual.missing()) {
      return role() + ": documentation is missing for " + manual.system();
    }
    return AlignAgentNote.of(role(), findings, "missing-docs", "manual and logs can be compared");
  }
}
