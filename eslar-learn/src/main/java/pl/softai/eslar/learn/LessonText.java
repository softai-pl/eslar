package pl.softai.eslar.learn;

final class LessonText {
  private LessonText() {}

  static Lesson parse(String teacher, TeachRequest request, String reply) {
    String supplement = request.note();
    float label = request.label() == null ? 0.5f : request.label();
    if (reply != null) {
      for (String line : reply.split("\\R")) {
        String trimmed = line.trim();
        if (trimmed.startsWith("label:")) {
          label = clamp(trimmed.substring("label:".length()).trim(), label);
        } else if (trimmed.startsWith("supplement:")) {
          supplement = trimmed.substring("supplement:".length()).trim();
        }
      }
      if (supplement.isBlank()) {
        supplement = reply.trim();
      }
    }
    if (request.label() != null) {
      label = request.label();
    }
    return new Lesson(teacher, request.note(), supplement, label);
  }

  private static float clamp(String raw, float fallback) {
    try {
      float value = Float.parseFloat(raw);
      if (value < 0f) {
        return 0f;
      }
      if (value > 1f) {
        return 1f;
      }
      return value;
    } catch (NumberFormatException ignored) {
      return fallback;
    }
  }

  static String quote(String text) {
    String value = text == null ? "" : text;
    return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "") + "\"";
  }

  static String field(String json, String key) {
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
    int start = json.indexOf('"', colon + 1);
    if (start < 0) {
      return "";
    }
    StringBuilder out = new StringBuilder();
    for (int i = start + 1; i < json.length(); i++) {
      char ch = json.charAt(i);
      if (ch == '\\' && i + 1 < json.length()) {
        char next = json.charAt(++i);
        out.append(next == 'n' ? '\n' : next);
        continue;
      }
      if (ch == '"') {
        break;
      }
      out.append(ch);
    }
    return out.toString();
  }
}
