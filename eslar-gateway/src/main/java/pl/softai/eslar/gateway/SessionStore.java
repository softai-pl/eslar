package pl.softai.eslar.gateway;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class SessionStore {
  private final Map<String, SessionPrincipal> sessions = new ConcurrentHashMap<>();
  private final Map<String, PendingLogin> pending = new ConcurrentHashMap<>();

  public String open(SessionPrincipal principal) {
    String id = UUID.randomUUID().toString();
    sessions.put(id, principal);
    return id;
  }

  public SessionPrincipal find(String id) {
    return id == null ? null : sessions.get(id);
  }

  public void close(String id) {
    if (id != null) {
      sessions.remove(id);
    }
  }

  public void remember(String state, PendingLogin login) {
    pending.put(state, login);
  }

  public PendingLogin take(String state) {
    return pending.remove(state);
  }

  public record PendingLogin(String verifier, String idp) {}
}
