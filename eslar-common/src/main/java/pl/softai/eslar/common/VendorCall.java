package pl.softai.eslar.common;

/**
 * Strategy for one vendor API: how to address the official endpoint and which headers to send.
 */
public interface VendorCall {
  String name();

  ExchangeRequest pull(LinkTarget target, String key);

  ExchangeRequest push(LinkTarget target, String key, String document);
}
