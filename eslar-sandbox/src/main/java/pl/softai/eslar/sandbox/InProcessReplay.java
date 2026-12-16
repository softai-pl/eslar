package pl.softai.eslar.sandbox;

import java.nio.charset.StandardCharsets;
import pl.softai.eslar.common.CanonicalEvent;

public final class InProcessReplay {
  public Verification run(CanonicalEvent event, String diff) {
    String pre = new String(event.body(), StandardCharsets.UTF_8);
    String change = diff == null ? "" : diff;
    return new Verification(pre, change, pre + change);
  }
}
