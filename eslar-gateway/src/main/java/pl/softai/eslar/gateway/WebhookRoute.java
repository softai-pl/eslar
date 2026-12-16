package pl.softai.eslar.gateway;

public final class WebhookRoute implements Route {
  @Override
  public String path() {
    return "/webhook";
  }

  @Override
  public String name() {
    return "webhook";
  }
}
