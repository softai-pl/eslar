package pl.softai.eslar.common;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public final class HttpChannel implements VendorChannel {
  private final HttpClient client;

  public HttpChannel() {
    this(HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build());
  }

  public HttpChannel(HttpClient client) {
    this.client = client;
  }

  @Override
  public boolean supports(String url) {
    return url != null && (url.startsWith("http://") || url.startsWith("https://"));
  }

  @Override
  public Exchange send(ExchangeRequest request) {
    HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(request.url()))
        .timeout(Duration.ofSeconds(30));
    request.headers().forEach(builder::header);
    byte[] body = request.body();
    if ("GET".equals(request.method())) {
      builder.GET();
    } else if ("POST".equals(request.method())) {
      builder.POST(HttpRequest.BodyPublishers.ofByteArray(body));
    } else {
      builder.method(request.method(), HttpRequest.BodyPublishers.ofByteArray(body));
    }
    try {
      HttpResponse<byte[]> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofByteArray());
      return new Exchange(response.statusCode(), response.body());
    } catch (IOException | InterruptedException failed) {
      if (failed instanceof InterruptedException) {
        Thread.currentThread().interrupt();
      }
      throw new IllegalStateException("vendor call failed: " + failed.getMessage(), failed);
    }
  }
}
