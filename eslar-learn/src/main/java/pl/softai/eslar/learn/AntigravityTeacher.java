package pl.softai.eslar.learn;

/** Antigravity is registered as its own teacher. The operator supplies the chat URL. */
public final class AntigravityTeacher extends OpenAiChatTeacher {
  public AntigravityTeacher(String url, String model, String token) {
    super("antigravity", url, model, token);
  }
}
