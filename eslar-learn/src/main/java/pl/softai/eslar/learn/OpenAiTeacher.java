package pl.softai.eslar.learn;

public final class OpenAiTeacher extends OpenAiChatTeacher {
  public OpenAiTeacher(String url, String model, String token) {
    super("openai", url, model, token);
  }
}
