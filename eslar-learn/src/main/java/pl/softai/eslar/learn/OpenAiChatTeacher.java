package pl.softai.eslar.learn;

import java.util.Map;

/** Template Method leaf: OpenAI-compatible chat completions. */
class OpenAiChatTeacher extends ChatTeacher {
  private final String name;
  private final String url;
  private final String model;
  private final String token;

  OpenAiChatTeacher(String name, String url, String model, String token) {
    this.name = name;
    this.url = url;
    this.model = model;
    this.token = token;
  }

  @Override
  public String name() {
    return name;
  }

  @Override
  String endpoint() {
    return url;
  }

  @Override
  Map<String, String> headers() {
    return Map.of("Authorization", "Bearer " + token);
  }

  @Override
  String body(String prompt) {
    return "{\"model\":" + LessonText.quote(model)
        + ",\"messages\":[{\"role\":\"user\",\"content\":" + LessonText.quote(prompt) + "}]}";
  }

  @Override
  String parse(String response) {
    return LessonText.field(response, "content");
  }
}
