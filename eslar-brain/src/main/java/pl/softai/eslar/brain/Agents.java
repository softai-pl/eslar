package pl.softai.eslar.brain;

import pl.softai.eslar.common.CanonicalEvent;

final class Architect implements Agent {
  @Override
  public String role() {
    return "architect";
  }

  @Override
  public String note(CanonicalEvent event) {
    return event.source();
  }
}

final class Developer implements Agent {
  @Override
  public String role() {
    return "developer";
  }

  @Override
  public String note(CanonicalEvent event) {
    return event.source();
  }
}

final class SecOpsAuditor implements Agent {
  @Override
  public String role() {
    return "secops";
  }

  @Override
  public String note(CanonicalEvent event) {
    return event.source();
  }
}

final class CodeReviewer implements Agent {
  @Override
  public String role() {
    return "reviewer";
  }

  @Override
  public String note(CanonicalEvent event) {
    return event.source();
  }
}
