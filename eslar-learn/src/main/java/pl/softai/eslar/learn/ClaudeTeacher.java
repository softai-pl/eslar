package pl.softai.eslar.learn;

import java.util.Map;

public final class ClaudeTeacher extends ChatTeacher {
  private final String url;
  private final String model;
  private final String token;

  public ClaudeTeacher(String url, String model, String token) {
    this.url = url;
    this.model = model;
    this.token = token;
  }

  @Override
  public String name() {
    return "claude";
  }

  @Override
  String endpoint() {
    return url;
  }

  @Override
  Map<String, String> headers() {
    return Map.of("x-api-key", token, "anthropic-version", "2023-06-01");
  }

  @Override
  String body(String prompt) {
    return "{\"model\":" + LessonText.quote(model)
        + ",\"max_tokens\":800,\"messages\":[{\"role\":\"user\",\"content\":"
        + LessonText.quote(prompt) + "}]}";
  }

  @Override
  String parse(String response) {
    return LessonText.field(response, "text");
  }
}
