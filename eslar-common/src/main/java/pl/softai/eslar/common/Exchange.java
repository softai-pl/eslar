package pl.softai.eslar.common;

public record Exchange(int status, byte[] body) {
  public Exchange {
    body = body == null ? new byte[0] : body.clone();
  }

  @Override
  public byte[] body() {
    return body.clone();
  }

  public boolean ok() {
    return status >= 200 && status < 300;
  }
}
