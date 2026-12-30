package pl.softai.eslar.gateway;

import com.sun.net.httpserver.HttpExchange;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

final class ConsoleIo {
  private ConsoleIo() {}

  static void send(HttpExchange exchange, int status, String type, String body) throws IOException {
    byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
    exchange.getResponseHeaders().set("Content-Type", type);
    exchange.sendResponseHeaders(status, bytes.length);
    exchange.getResponseBody().write(bytes);
    exchange.close();
  }

  static void redirect(HttpExchange exchange, String location) throws IOException {
    exchange.getResponseHeaders().set("Location", location);
    exchange.sendResponseHeaders(302, -1);
    exchange.close();
  }

  static void redirect(HttpExchange exchange, String location, String cookie) throws IOException {
    exchange.getResponseHeaders().add("Set-Cookie", cookie);
    redirect(exchange, location);
  }

  static String cookie(HttpExchange exchange, String name) {
    String header = exchange.getRequestHeaders().getFirst("Cookie");
    if (header == null) {
      return "";
    }
    for (String part : header.split(";")) {
      String item = part.trim();
      if (item.startsWith(name + "=")) {
        return item.substring(name.length() + 1);
      }
    }
    return "";
  }

  static Map<String, String> query(HttpExchange exchange) {
    return form(exchange.getRequestURI().getRawQuery());
  }

  static String json(Map<String, String> fields) {
    StringBuilder out = new StringBuilder("{");
    boolean first = true;
    for (Map.Entry<String, String> field : fields.entrySet()) {
      if (!first) {
        out.append(',');
      }
      first = false;
      out.append('"').append(escape(field.getKey())).append("\":\"").append(escape(field.getValue())).append('"');
    }
    return out.append('}').toString();
  }

  static String read(HttpExchange exchange) throws IOException {
    try (InputStream in = exchange.getRequestBody()) {
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
  }

  static Map<String, String> form(String body) {
    Map<String, String> fields = new LinkedHashMap<>();
    if (body == null || body.isBlank()) {
      return fields;
    }
    for (String pair : body.split("&")) {
      int split = pair.indexOf('=');
      if (split < 0) {
        continue;
      }
      String key = URLDecoder.decode(pair.substring(0, split), StandardCharsets.UTF_8);
      String value = URLDecoder.decode(pair.substring(split + 1), StandardCharsets.UTF_8);
      fields.put(key, value);
    }
    return fields;
  }

  static String jsonNotes(Iterable<String> notes) {
    StringBuilder out = new StringBuilder("{\"notes\":[");
    boolean first = true;
    for (String note : notes) {
      if (!first) {
        out.append(',');
      }
      first = false;
      out.append('"').append(escape(note)).append('"');
    }
    return out.append("]}").toString();
  }

  static String jsonError(String message) {
    return "{\"error\":\"" + escape(message) + "\"}";
  }

  static String escape(String text) {
    return text.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
  }
}
