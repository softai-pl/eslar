package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import pl.softai.eslar.common.LinkTarget;
import pl.softai.eslar.connectors.LiveSync;

/** Prints the alignment report. Pushes ticket drafts when an ITSM URL is set. */
public final class AlignPublisher {
  private AlignPublisher() {}

  public static List<String> publish(Map<String, String> flags, AlignmentReport report) {
    List<String> lines = new ArrayList<>(report.lines());
    String url = flags.get("itsm-url");
    if (url == null || url.isBlank() || report.tickets().isEmpty()) {
      return lines;
    }
    String adapter = flags.getOrDefault("itsm", "jira");
    LiveSync sync = new LiveSync();
    LinkTarget target = new LinkTarget(
        url,
        flags.getOrDefault("token", ""),
        "",
        "",
        flags.getOrDefault("itsm-scope", ""),
        "");
    for (TicketDraft ticket : report.tickets()) {
      String marker = sync.push(adapter, target, flags.getOrDefault("itsm-key", ""), ticket.body());
      lines.add("itsm: " + marker);
    }
    return lines;
  }
}
