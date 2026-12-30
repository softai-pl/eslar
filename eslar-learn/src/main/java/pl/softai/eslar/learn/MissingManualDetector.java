package pl.softai.eslar.learn;

import java.util.List;

public final class MissingManualDetector implements GapDetector {
  @Override
  public List<Finding> detect(Manual manual, LogBook logs) {
    if (!manual.missing()) {
      return List.of();
    }
    return List.of(new Finding(
        "missing-docs",
        manual.system(),
        "logs are present and documentation is empty",
        "Add the system manual, API notes, and component list before scoring alignment."));
  }
}
