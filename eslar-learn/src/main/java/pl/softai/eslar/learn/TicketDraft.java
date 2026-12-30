package pl.softai.eslar.learn;

/** Draft ITSM ticket. LiveSync can push the body when a tenant URL is supplied. */
public record TicketDraft(String adapter, String title, String body) {
  public TicketDraft {
    if (adapter == null || adapter.isBlank() || title == null || title.isBlank()) {
      throw new IllegalArgumentException("ticket adapter and title are required");
    }
    body = body == null ? "" : body;
  }

  public String line() {
    return "ticket: " + adapter + " | " + title;
  }
}
