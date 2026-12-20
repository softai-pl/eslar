package pl.softai.eslar.common;

/**
 * Strategy for one physical transport. HTTP, UDP and a vendor SDK each implement this.
 */
public interface VendorChannel {
  boolean supports(String url);

  Exchange send(ExchangeRequest request);
}
