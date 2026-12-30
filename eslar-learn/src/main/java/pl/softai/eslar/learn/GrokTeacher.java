package pl.softai.eslar.learn;

public final class GrokTeacher extends OpenAiChatTeacher {
  public GrokTeacher(String url, String model, String token) {
    super("grok", url, model, token);
  }
}
