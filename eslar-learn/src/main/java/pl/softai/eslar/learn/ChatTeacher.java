package pl.softai.eslar.learn;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/** Template Method (GoF): POST one chat request, then parse the provider reply. */
abstract class ChatTeacher implements LessonTeacher {
  private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

  @Override
  public Lesson teach(TeachRequest request) {
    try {
      HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(endpoint()))
          .timeout(Duration.ofSeconds(60))
          .header("Content-Type", "application/json")
          .POST(HttpRequest.BodyPublishers.ofString(body(request.prompt())));
      for (Map.Entry<String, String> header : headers().entrySet()) {
        builder.header(header.getKey(), header.getValue());
      }
      HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
      if (response.statusCode() < 200 || response.statusCode() >= 300) {
        throw new IllegalStateException(name() + " teacher failed: HTTP " + response.statusCode());
      }
      return LessonText.parse(name(), request, parse(response.body()));
    } catch (InterruptedException failed) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException(name() + " teacher failed: " + failed.getMessage(), failed);
    } catch (java.io.IOException failed) {
      throw new IllegalStateException(name() + " teacher failed: " + failed.getMessage(), failed);
    }
  }

  abstract String endpoint();

  abstract Map<String, String> headers();

  abstract String body(String prompt);

  abstract String parse(String response);
}
