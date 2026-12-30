package pl.softai.eslar.learn;

import java.util.List;
import java.util.Locale;

/** A fault is visible in logs and the manual has no recovery or error section. */
public final class FaultWithoutDocDetector implements GapDetector {
  @Override
  public List<Finding> detect(Manual manual, LogBook logs) {
    if (manual.missing() || !hasFault(logs.text()) || hasRecovery(manual.text())) {
      return List.of();
    }
    return List.of(new Finding(
        "fault-without-doc",
        manual.system(),
        "logs contain a fault and the documentation has no error or recovery section",
        "Add the documented failure mode, owner, and the fix that an ITSM ticket should carry."));
  }

  private static boolean hasFault(String text) {
    String lowered = text.toLowerCase(Locale.ROOT);
    return lowered.contains("error")
        || lowered.contains("fail")
        || lowered.contains("exception")
        || lowered.contains("panic")
        || lowered.contains("denied");
  }

  private static boolean hasRecovery(String text) {
    String lowered = text.toLowerCase(Locale.ROOT);
    return lowered.contains("error")
        || lowered.contains("fail")
        || lowered.contains("recover")
        || lowered.contains("troubleshoot")
        || lowered.contains("incident");
  }
}
