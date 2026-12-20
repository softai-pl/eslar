package pl.softai.eslar.ingestion;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import pl.softai.eslar.common.Exchange;
import pl.softai.eslar.common.ExchangeRequest;
import pl.softai.eslar.common.VendorChannel;

/**
 * Reads or writes a local process stream file. URL form: file:///path
 */
public final class StdoutChannel implements VendorChannel {
  @Override
  public boolean supports(String url) {
    return url != null && url.startsWith("file:");
  }

  @Override
  public Exchange send(ExchangeRequest request) {
    try {
      Path path = Path.of(java.net.URI.create(request.url()));
      if ("WRITE".equals(request.method())) {
        Files.write(path, request.body());
        return new Exchange(200, request.body());
      }
      byte[] body = Files.readAllBytes(path);
      return new Exchange(200, body);
    } catch (Exception failed) {
      throw new IllegalStateException(
          "stdout stream failed: " + failed.getMessage() + " " + new String(request.body(), StandardCharsets.UTF_8),
          failed);
    }
  }
}
