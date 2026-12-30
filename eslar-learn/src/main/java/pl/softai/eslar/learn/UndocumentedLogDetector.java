package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Logs name a component or fault that the documentation never mentions. */
public final class UndocumentedLogDetector implements GapDetector {
  @Override
  public List<Finding> detect(Manual manual, LogBook logs) {
    if (manual.missing()) {
      return List.of();
    }
    List<Finding> findings = new ArrayList<>();
    for (String component : logs.components()) {
      if (component.length() < 5 || Names.mentions(manual.text(), component)) {
        continue;
      }
      if (!looksObserved(component, logs.text())) {
        continue;
      }
      if (!onFaultLine(component, logs.text()) && !logs.text().toLowerCase().contains(component + "[")) {
        continue;
      }
      findings.add(new Finding(
          "undocumented-log",
          component,
          "logs mention " + component + " and the documentation does not",
          "Document " + component + " or treat the log line as an unexpected runtime part."));
    }
    return findings;
  }

  private static boolean looksObserved(String component, String logs) {
    String lowered = logs.toLowerCase(Locale.ROOT);
    return lowered.contains(component + "[")
        || lowered.contains("error")
        || lowered.contains("fail")
        || lowered.contains("exception");
  }

  private static boolean onFaultLine(String component, String logs) {
    for (String line : logs.split("\\R")) {
      String lowered = line.toLowerCase(Locale.ROOT);
      if (lowered.contains(component)
          && (lowered.contains("error")
              || lowered.contains("fail")
              || lowered.contains("exception")
              || lowered.contains("panic"))) {
        return true;
      }
    }
    return false;
  }
}
