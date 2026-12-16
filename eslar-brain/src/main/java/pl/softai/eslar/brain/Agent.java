package pl.softai.eslar.brain;

import pl.softai.eslar.common.CanonicalEvent;

public interface Agent {
  String role();

  String note(CanonicalEvent event);
}
