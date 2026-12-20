package pl.softai.eslar.common;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Picks a {@link VendorCall} and a {@link VendorChannel}, then performs the exchange.
 */
public final class LiveLink {
  private final List<VendorCall> calls = new ArrayList<>();
  private final List<VendorChannel> channels = new ArrayList<>();

  public void add(VendorCall call) {
    calls.add(call);
  }

  public void add(VendorChannel channel) {
    channels.add(channel);
  }

  public VendorCall call(String name) {
    for (VendorCall call : calls) {
      if (call.name().equals(name)) {
        return call;
      }
    }
    return null;
  }

  public byte[] pull(String name, LinkTarget target, String key) {
    VendorCall call = require(name);
    return execute(call.pull(target, key));
  }

  public byte[] push(String name, LinkTarget target, String key, String document) {
    VendorCall call = require(name);
    return execute(call.push(target, key, document));
  }

  private VendorCall require(String name) {
    VendorCall call = call(name);
    if (call == null) {
      throw new IllegalArgumentException("unknown vendor call: " + name);
    }
    return call;
  }

  private byte[] execute(ExchangeRequest request) {
    for (VendorChannel channel : channels) {
      if (channel.supports(request.url())) {
        Exchange exchange = channel.send(request);
        if (!exchange.ok()) {
          String detail = new String(exchange.body(), StandardCharsets.UTF_8);
          throw new IllegalStateException("vendor HTTP " + exchange.status() + " for " + request.url()
              + (detail.isBlank() ? "" : ": " + detail));
        }
        return exchange.body();
      }
    }
    throw new IllegalStateException("no channel for " + request.url());
  }
}
