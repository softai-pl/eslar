package pl.softai.eslar.connectors;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class JsonText {
  private final Object value;

  private JsonText(Object value) {
    this.value = value;
  }

  static JsonText parse(byte[] raw) {
    if (raw == null) {
      return new JsonText(null);
    }
    return parse(new String(raw, StandardCharsets.UTF_8));
  }

  static JsonText parse(String raw) {
    if (raw == null) {
      return new JsonText(null);
    }
    try {
      return new JsonText(new Parser(raw).parseValue());
    } catch (ParseStop stopped) {
      return new JsonText(null);
    }
  }

  String text(Object... path) {
    Object current = value;
    for (Object step : path) {
      if (current == null) {
        return null;
      }
      if (step instanceof String key) {
        if (!(current instanceof Map<?, ?> map)) {
          return null;
        }
        current = map.get(key);
      } else if (step instanceof Integer index) {
        if (!(current instanceof List<?> list) || index < 0 || index >= list.size()) {
          return null;
        }
        current = list.get(index);
      } else {
        return null;
      }
    }
    if (current instanceof String text) {
      return text;
    }
    if (current instanceof Number || current instanceof Boolean) {
      return current.toString();
    }
    return null;
  }

  private static final class ParseStop extends RuntimeException {
    private static final long serialVersionUID = 1L;
  }

  private static final class Parser {
    private final String text;
    private int index;

    Parser(String text) {
      this.text = text;
    }

    Object parseValue() {
      skip();
      if (index >= text.length()) {
        throw new ParseStop();
      }
      char current = text.charAt(index);
      if (current == '{') {
        return parseObject();
      }
      if (current == '[') {
        return parseArray();
      }
      if (current == '"') {
        return parseString();
      }
      if (current == 't' || current == 'f') {
        return parseBoolean();
      }
      if (current == 'n') {
        return parseNull();
      }
      return parseNumber();
    }

    private Map<String, Object> parseObject() {
      expect('{');
      Map<String, Object> map = new LinkedHashMap<>();
      skip();
      if (peek('}')) {
        index++;
        return map;
      }
      while (index < text.length()) {
        skip();
        String key = parseString();
        skip();
        expect(':');
        map.put(key, parseValue());
        skip();
        if (peek('}')) {
          index++;
          return map;
        }
        expect(',');
      }
      throw new ParseStop();
    }

    private List<Object> parseArray() {
      expect('[');
      List<Object> list = new ArrayList<>();
      skip();
      if (peek(']')) {
        index++;
        return list;
      }
      while (index < text.length()) {
        list.add(parseValue());
        skip();
        if (peek(']')) {
          index++;
          return list;
        }
        expect(',');
      }
      throw new ParseStop();
    }

    private String parseString() {
      expect('"');
      StringBuilder out = new StringBuilder();
      while (index < text.length()) {
        char current = text.charAt(index++);
        if (current == '"') {
          return out.toString();
        }
        if (current != '\\') {
          out.append(current);
          continue;
        }
        if (index >= text.length()) {
          throw new ParseStop();
        }
        char escaped = text.charAt(index++);
        switch (escaped) {
          case '"', '\\', '/' -> out.append(escaped);
          case 'b' -> out.append('\b');
          case 'f' -> out.append('\f');
          case 'n' -> out.append('\n');
          case 'r' -> out.append('\r');
          case 't' -> out.append('\t');
          case 'u' -> out.append(parseHex());
          default -> throw new ParseStop();
        }
      }
      throw new ParseStop();
    }

    private char parseHex() {
      if (index + 4 > text.length()) {
        throw new ParseStop();
      }
      try {
        char value = (char) Integer.parseInt(text.substring(index, index + 4), 16);
        index += 4;
        return value;
      } catch (NumberFormatException bad) {
        throw new ParseStop();
      }
    }

    private Boolean parseBoolean() {
      if (text.startsWith("true", index)) {
        index += 4;
        return Boolean.TRUE;
      }
      if (text.startsWith("false", index)) {
        index += 5;
        return Boolean.FALSE;
      }
      throw new ParseStop();
    }

    private Object parseNull() {
      if (!text.startsWith("null", index)) {
        throw new ParseStop();
      }
      index += 4;
      return null;
    }

    private String parseNumber() {
      int start = index;
      while (index < text.length()) {
        char current = text.charAt(index);
        if ((current >= '0' && current <= '9') || current == '-' || current == '+' || current == '.'
            || current == 'e' || current == 'E') {
          index++;
          continue;
        }
        break;
      }
      if (start == index) {
        throw new ParseStop();
      }
      return text.substring(start, index);
    }

    private void skip() {
      while (index < text.length() && Character.isWhitespace(text.charAt(index))) {
        index++;
      }
    }

    private void expect(char wanted) {
      skip();
      if (index >= text.length() || text.charAt(index) != wanted) {
        throw new ParseStop();
      }
      index++;
    }

    private boolean peek(char wanted) {
      return index < text.length() && text.charAt(index) == wanted;
    }
  }
}
