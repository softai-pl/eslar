package pl.softai.eslar.learn;

import java.util.List;

public final class DeveloperAlignAgent implements AlignAgent {
  @Override
  public String role() {
    return "developer";
  }

  @Override
  public String note(Manual manual, LogBook logs, List<Finding> findings) {
    return AlignAgentNote.of(role(), findings, "undocumented-log", "log parts are named in the documentation");
  }
}
