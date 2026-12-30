package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;
import pl.softai.eslar.connectors.AdapterCatalog;

/** Factory Method: one ITSM adapter name drafts a ticket per finding. */
public final class TicketFactory {
  private TicketFactory() {}

  public static List<TicketDraft> draft(String adapter, Manual manual, List<Finding> findings) {
    AdapterCatalog catalog = new AdapterCatalog();
    AdapterCatalog.registerStandard(catalog);
    String name = adapter == null || adapter.isBlank() ? "jira" : adapter;
    if (catalog.create(name) == null) {
      throw new IllegalArgumentException("unknown adapter: " + name);
    }
    List<TicketDraft> tickets = new ArrayList<>();
    for (Finding finding : findings) {
      tickets.add(new TicketDraft(
          name,
          "ESLAR " + finding.kind() + " " + finding.subject(),
          finding.evidence() + "\n" + finding.suggestion() + "\nsystem: " + manual.system()));
    }
    return tickets;
  }
}
