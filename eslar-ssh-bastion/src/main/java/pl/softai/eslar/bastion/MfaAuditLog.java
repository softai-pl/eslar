package pl.softai.eslar.bastion;

import java.util.ArrayList;
import java.util.List;

public final class MfaAuditLog {
  private final List<String> entries = new ArrayList<>();

  public void record(String principal, String action) {
    entries.add(principal + " " + action);
  }

  public List<String> entries() {
    return List.copyOf(entries);
  }
}
