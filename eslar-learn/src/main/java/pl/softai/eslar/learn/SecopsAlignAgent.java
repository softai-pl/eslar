package pl.softai.eslar.learn;

import java.util.List;

public final class SecopsAlignAgent implements AlignAgent {
  @Override
  public String role() {
    return "secops";
  }

  @Override
  public String note(Manual manual, LogBook logs, List<Finding> findings) {
    return AlignAgentNote.of(role(), findings, "fault-without-doc", "fault lines have a documentation anchor");
  }
}
