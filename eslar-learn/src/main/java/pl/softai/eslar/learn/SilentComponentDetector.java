package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;

/** Documentation names a component that the logs never mention. */
public final class SilentComponentDetector implements GapDetector {
  @Override
  public List<Finding> detect(Manual manual, LogBook logs) {
    if (manual.missing()) {
      return List.of();
    }
    List<Finding> findings = new ArrayList<>();
    for (String component : manual.components()) {
      if (component.length() < 4
          || component.equals(manual.system())
          || Names.mentions(logs.text(), component)) {
        continue;
      }
      findings.add(new Finding(
          "silent-component",
          component,
          "documentation names " + component + " and the logs do not",
          "Confirm whether " + component + " is deployed, then add its health or error logs."));
    }
    return findings;
  }
}
