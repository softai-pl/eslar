package pl.softai.eslar.brain;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;
import pl.softai.eslar.common.CanonicalEvent;

class ConsensusTest {
  @Test
  void collectsANoteFromEachRole() {
    AgentCatalog catalog = new AgentCatalog();
    AgentCatalog.registerStandard(catalog);
    List<String> notes = new Consensus(new LengthScorer())
        .review(catalog.all(), new CanonicalEvent("loopback", new byte[] {1}));
    assertEquals(
        List.of("score: 1.0", "architect: loopback", "developer: loopback", "secops: loopback", "reviewer: loopback"),
        notes);
  }
}
