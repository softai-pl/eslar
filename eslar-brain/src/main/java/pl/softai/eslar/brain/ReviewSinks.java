package pl.softai.eslar.brain;

import java.util.Map;
import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.connectors.LiveSync;

/** Factory Method: ITSM URL selects SyncedReview; otherwise PrintedReview. */
public final class ReviewSinks {
  private ReviewSinks() {}

  public static ReviewSink open(Map<String, String> flags) {
    if (flags == null) {
      throw new IllegalArgumentException("flags are required");
    }
    String url = flags.get("itsm-url");
    if (url == null || url.isBlank()) {
      return new PrintedReview();
    }
    String adapter = flags.get("itsm");
    if (adapter == null || adapter.isBlank()) {
      throw new IllegalArgumentException("missing --itsm");
    }
    LinkTarget target = new LinkTarget(
        url,
        flags.getOrDefault("token", ""),
        "",
        "",
        flags.getOrDefault("itsm-scope", ""),
        "");
    return new SyncedReview(new LiveSync(), adapter, target, flags.getOrDefault("itsm-key", ""));
  }
}
