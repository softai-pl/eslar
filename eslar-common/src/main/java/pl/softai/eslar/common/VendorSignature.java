package pl.softai.eslar.common;

/**
 * Names the official API and the Java SDK for one system.
 * A signature is not a live client and does not open a connection.
 */
public record VendorSignature(String api, String sdk) {
  public VendorSignature {
    if (api == null || api.isBlank()) {
      throw new IllegalArgumentException("api is required");
    }
    if (sdk == null || sdk.isBlank()) {
      throw new IllegalArgumentException("sdk is required");
    }
  }

  public static VendorSignature http(String api) {
    return new VendorSignature(api, "no official Java SDK");
  }
}
