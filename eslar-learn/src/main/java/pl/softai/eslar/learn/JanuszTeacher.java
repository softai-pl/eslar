package pl.softai.eslar.learn;

import java.util.Map;

/** Local LLM used by Janusz in softai-dev: Ollama chat on loopback. */
public final class JanuszTeacher extends ChatTeacher {
  private final String url;
  private final String model;

  public JanuszTeacher(String url, String model) {
    this.url = url;
    this.model = model;
  }

  @Override
  public String name() {
    return "janusz";
  }

  @Override
  String endpoint() {
    return url;
  }

  @Override
  Map<String, String> headers() {
    return Map.of();
  }

  @Override
  String body(String prompt) {
    return "{\"model\":" + LessonText.quote(model)
        + ",\"stream\":false,\"messages\":[{\"role\":\"system\",\"content\":"
        + LessonText.quote("You teach ESLAR. Reply with label and supplement only.")
        + "},{\"role\":\"user\",\"content\":" + LessonText.quote(prompt) + "}]}";
  }

  @Override
  String parse(String response) {
    return LessonText.field(response, "content");
  }
}
