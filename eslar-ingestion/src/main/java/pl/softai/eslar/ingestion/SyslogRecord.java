package pl.softai.eslar.ingestion;

import java.nio.charset.StandardCharsets;

final class SyslogRecord {
  private SyslogRecord() {}

  static byte[] message(byte[] raw) {
    if (raw == null) {
      return null;
    }
    String frame = new String(raw, StandardCharsets.UTF_8);
    int priEnd = frame.indexOf('>');
    if (!frame.startsWith("<") || priEnd < 2 || priEnd + 2 >= frame.length()) {
      return null;
    }
    if (frame.charAt(priEnd + 1) != '1' || frame.charAt(priEnd + 2) != ' ') {
      return null;
    }
    String rest = frame.substring(priEnd + 3);
    int position = 0;
    for (int field = 0; field < 5; field++) {
      int space = rest.indexOf(' ', position);
      if (space < 0) {
        return null;
      }
      position = space + 1;
    }
    if (position >= rest.length()) {
      return null;
    }
    int messageAt;
    if (rest.charAt(position) == '-') {
      messageAt = position + 2;
      if (position + 1 >= rest.length() || rest.charAt(position + 1) != ' ') {
        return null;
      }
    } else if (rest.charAt(position) == '[') {
      int end = rest.indexOf("] ", position);
      if (end < 0) {
        return null;
      }
      messageAt = end + 2;
    } else {
      return null;
    }
    if (messageAt > rest.length()) {
      return null;
    }
    String message = rest.substring(messageAt);
    if (message.isEmpty()) {
      return null;
    }
    return message.getBytes(StandardCharsets.UTF_8);
  }
}
