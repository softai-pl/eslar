package pl.softai.eslar.brain;

import java.util.ArrayList;
import java.util.List;
import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.connectors.LiveSync;

/** Prints Consensus notes, then pushes them through LiveSync. */
public final class SyncedReview implements ReviewSink {
  private final LiveSync sync;
  private final String adapter;
  private final LinkTarget target;
  private final String key;

  public SyncedReview(LiveSync sync, String adapter, LinkTarget target, String key) {
    if (sync == null || adapter == null || adapter.isBlank() || target == null) {
      throw new IllegalArgumentException("sync, adapter, and target are required");
    }
    this.sync = sync;
    this.adapter = adapter;
    this.target = target;
    this.key = key == null ? "" : key;
  }

  @Override
  public List<String> publish(List<String> notes) {
    if (notes == null) {
      throw new IllegalArgumentException("notes are required");
    }
    String marker = sync.push(adapter, target, key, String.join("\n", notes));
    List<String> published = new ArrayList<>(notes);
    published.add("itsm: " + marker);
    return published;
  }
}
