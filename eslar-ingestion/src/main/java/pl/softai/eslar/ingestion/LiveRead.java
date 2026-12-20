package pl.softai.eslar.ingestion;

import pl.softai.eslar.common.CanonicalEvent;
import pl.softai.eslar.common.HttpChannel;
import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.common.LiveLink;
import pl.softai.eslar.common.VendorCall;

/**
 * Live telemetry exchange: official call, then the existing canonical mapper.
 */
public final class LiveRead {
  private final SourceCatalog sources;
  private final LiveLink link;

  public LiveRead() {
    this(defaultLink());
  }

  public LiveRead(LiveLink link) {
    this.sources = new SourceCatalog();
    SourceCatalog.registerStandard(sources);
    this.link = link;
  }

  public static LiveLink defaultLink() {
    LiveLink link = new LiveLink();
    link.add(new HttpChannel());
    link.add(new SyslogChannel());
    link.add(new StdoutChannel());
    for (VendorCall call : StandardCalls.all()) {
      link.add(call);
    }
    return link;
  }

  public CanonicalEvent pull(String name, LinkTarget target, String key) {
    TelemetrySource source = sources.create(name);
    if (source == null) {
      throw new IllegalArgumentException("unknown source: " + name);
    }
    return source.read(firstRecord(name, link.pull(name, target, key)));
  }

  private static byte[] firstRecord(String name, byte[] raw) {
    if (raw == null || raw.length == 0) {
      return raw;
    }
    String text = new String(raw, java.nio.charset.StandardCharsets.UTF_8).trim();
    if (("sentry".equals(name) || "journald".equals(name) || "grafana".equals(name))
        && text.startsWith("[")) {
      int start = text.indexOf('{');
      int end = text.lastIndexOf('}');
      if (start >= 0 && end > start) {
        if ("grafana".equals(name)) {
          return raw;
        }
        return text.substring(start, end + 1).getBytes(java.nio.charset.StandardCharsets.UTF_8);
      }
    }
    return raw;
  }

  public CanonicalEvent push(String name, LinkTarget target, String key, String document) {
    TelemetrySource source = sources.create(name);
    if (source == null) {
      throw new IllegalArgumentException("unknown source: " + name);
    }
    return source.read(link.push(name, target, key, document));
  }
}
