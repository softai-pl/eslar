package pl.softai.eslar.gateway;

final class OidcJson {
  private OidcJson() {}

  static String text(String json, String key) {
    if (json == null) {
      return "";
    }
    String needle = "\"" + key + "\"";
    int at = json.indexOf(needle);
    if (at < 0) {
      return "";
    }
    int colon = json.indexOf(':', at + needle.length());
    if (colon < 0) {
      return "";
    }
    int start = colon + 1;
    while (start < json.length() && Character.isWhitespace(json.charAt(start))) {
      start++;
    }
    if (start >= json.length()) {
      return "";
    }
    if (json.charAt(start) == '"') {
      int end = json.indexOf('"', start + 1);
      return end < 0 ? "" : json.substring(start + 1, end);
    }
    int end = start;
    while (end < json.length() && ",}]".indexOf(json.charAt(end)) < 0) {
      end++;
    }
    return json.substring(start, end).trim();
  }

  static boolean group(String json, String name) {
    return json != null && json.contains("\"" + name + "\"");
  }
}
