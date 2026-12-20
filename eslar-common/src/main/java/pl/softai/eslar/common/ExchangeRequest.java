package pl.softai.eslar.common;

import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ExchangeRequest {
  private final String method;
  private final String url;
  private final Map<String, String> headers;
  private final byte[] body;

  public ExchangeRequest(String method, String url, Map<String, String> headers, byte[] body) {
    if (method == null || method.isBlank()) {
      throw new IllegalArgumentException("method is required");
    }
    if (url == null || url.isBlank()) {
      throw new IllegalArgumentException("url is required");
    }
    this.method = method;
    this.url = url;
    this.headers = headers == null ? Map.of() : Map.copyOf(headers);
    this.body = body == null ? new byte[0] : body.clone();
  }

  public static ExchangeRequest get(String url, Map<String, String> headers) {
    return new ExchangeRequest("GET", url, headers, new byte[0]);
  }

  public static ExchangeRequest post(String url, Map<String, String> headers, String json) {
    Map<String, String> withType = new LinkedHashMap<>();
    if (headers != null) {
      withType.putAll(headers);
    }
    withType.putIfAbsent("Content-Type", "application/json");
    byte[] body = json == null ? new byte[0] : json.getBytes(StandardCharsets.UTF_8);
    return new ExchangeRequest("POST", url, withType, body);
  }

  public String method() {
    return method;
  }

  public String url() {
    return url;
  }

  public Map<String, String> headers() {
    return headers;
  }

  public byte[] body() {
    return body.clone();
  }
}
