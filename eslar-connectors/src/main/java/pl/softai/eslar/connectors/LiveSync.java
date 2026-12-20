package pl.softai.eslar.connectors;

import java.nio.charset.StandardCharsets;

import pl.softai.eslar.common.HttpChannel;
import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.common.LiveLink;
import pl.softai.eslar.common.VendorCall;

/**
 * Live ITSM exchange: official HTTP call, then the existing document mapper.
 */
public final class LiveSync {
  private final AdapterCatalog adapters;
  private final LiveLink link;

  public LiveSync() {
    this(defaultLink());
  }

  public LiveSync(LiveLink link) {
    this.adapters = new AdapterCatalog();
    AdapterCatalog.registerStandard(adapters);
    this.link = link;
  }

  public static LiveLink defaultLink() {
    LiveLink link = new LiveLink();
    link.add(new HttpChannel());
    for (VendorCall call : StandardCalls.all()) {
      link.add(call);
    }
    return link;
  }

  public String pull(String name, LinkTarget target, String key) {
    ItsmAdapter adapter = adapters.create(name);
    if (adapter == null) {
      throw new IllegalArgumentException("unknown adapter: " + name);
    }
    byte[] raw = link.pull(name, target, key);
    return adapter.sync(new String(raw, StandardCharsets.UTF_8));
  }

  public String push(String name, LinkTarget target, String key, String document) {
    ItsmAdapter adapter = adapters.create(name);
    if (adapter == null) {
      throw new IllegalArgumentException("unknown adapter: " + name);
    }
    byte[] raw = link.push(name, target, key, document);
    return adapter.sync(new String(raw, StandardCharsets.UTF_8));
  }
}
