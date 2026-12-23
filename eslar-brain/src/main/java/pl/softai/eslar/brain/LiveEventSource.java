package pl.softai.eslar.brain;

import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.ingestion.LiveRead;

/** Adapter from LiveRead into the Consensus event contract. */
public final class LiveEventSource implements EventSource {
  private final LiveRead live;
  private final String name;
  private final LinkTarget target;
  private final String key;

  public LiveEventSource(String name, LinkTarget target, String key) {
    this(new LiveRead(), name, target, key);
  }

  public LiveEventSource(LiveRead live, String name, LinkTarget target, String key) {
    if (live == null || name == null || name.isBlank() || target == null) {
      throw new IllegalArgumentException("live source, name, and target are required");
    }
    this.live = live;
    this.name = name;
    this.target = target;
    this.key = key == null ? "" : key;
  }

  @Override
  public CanonicalEvent read() {
    return live.pull(name, target, key);
  }
}
