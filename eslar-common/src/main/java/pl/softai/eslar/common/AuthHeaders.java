package pl.softai.eslar.common;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AuthHeaders {
  private AuthHeaders() {}

  public static Map<String, String> bearerOrBasic(LinkTarget target) {
    Map<String, String> headers = new LinkedHashMap<>();
    headers.put("Accept", "application/json");
    if (!target.user().isBlank()) {
      String raw = target.user() + ":" + target.token();
      String encoded = Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
      headers.put("Authorization", "Basic " + encoded);
    } else if (!target.token().isBlank()) {
      headers.put("Authorization", "Bearer " + target.token());
    }
    return headers;
  }

  public static Map<String, String> header(LinkTarget target, String name) {
    Map<String, String> headers = new LinkedHashMap<>();
    headers.put("Accept", "application/json");
    if (!target.token().isBlank()) {
      headers.put(name, target.token());
    }
    return headers;
  }

  public static Map<String, String> prefixed(LinkTarget target, String prefix) {
    Map<String, String> headers = new LinkedHashMap<>();
    headers.put("Accept", "application/json");
    if (!target.token().isBlank()) {
      headers.put("Authorization", prefix + target.token());
    }
    return headers;
  }
}
