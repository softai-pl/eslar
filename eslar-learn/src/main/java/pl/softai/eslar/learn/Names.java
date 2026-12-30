package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Extracts component names from documentation or logs. */
final class Names {
  private static final Pattern TOKEN = Pattern.compile("[A-Za-z][A-Za-z0-9._-]{2,}");
  private static final Set<String> STOP = Set.of(
      "the", "and", "for", "with", "from", "that", "this", "when", "into", "then",
      "http", "https", "json", "api", "docs", "latest", "com", "org", "GET", "POST");

  private Names() {}

  static List<String> of(String text) {
    return tokens(text);
  }

  static List<String> documented(String system, String text) {
    Set<String> names = new LinkedHashSet<>();
    if (system != null && !system.isBlank()) {
      names.add(system.toLowerCase(Locale.ROOT));
    }
    if (text != null) {
      Matcher ticks = Pattern.compile("`([^`]+)`").matcher(text);
      while (ticks.find()) {
        names.addAll(tokens(ticks.group(1)));
      }
    }
    if (names.size() <= 1) {
      names.addAll(tokens(text));
    }
    names.removeAll(STOP);
    return new ArrayList<>(names);
  }

  private static List<String> tokens(String text) {
    Set<String> names = new LinkedHashSet<>();
    if (text == null || text.isBlank()) {
      return List.of();
    }
    Matcher matcher = TOKEN.matcher(text);
    while (matcher.find()) {
      String token = matcher.group().toLowerCase(Locale.ROOT);
      if (!STOP.contains(token) && token.length() >= 3) {
        names.add(token);
      }
    }
    return new ArrayList<>(names);
  }

  static boolean mentions(String text, String name) {
    return text != null && name != null && text.toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT));
  }
}
