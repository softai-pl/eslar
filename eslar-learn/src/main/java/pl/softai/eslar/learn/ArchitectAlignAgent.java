package pl.softai.eslar.learn;

import java.util.List;

public final class ArchitectAlignAgent implements AlignAgent {
  @Override
  public String role() {
    return "architect";
  }

  @Override
  public String note(Manual manual, LogBook logs, List<Finding> findings) {
    return AlignAgentNote.of(role(), findings, "silent-component", "documented components are visible in the logs");
  }
}
