package pl.softai.eslar.sandbox;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import pl.softai.eslar.common.CanonicalEvent;

class SandboxTest {
  @Test
  void replayKeepsPreDiffAndPost() {
    CanonicalEvent event = new CanonicalEvent("loopback", "ping".getBytes());
    Verification sample = new InProcessReplay().run(event, "+ok");
    assertEquals("ping", sample.preState());
    assertEquals("+ok", sample.diff());
    assertEquals("ping+ok", sample.postState());
  }

  @Test
  void cloudProfilePointsAtItsValuesFile() throws Exception {
    CloudCatalog catalog = new CloudCatalog();
    CloudCatalog.registerStandard(catalog);
    for (String name : new String[] {"gcp", "aws", "azure"}) {
      CloudProfile profile = catalog.create(name);
      assertNotNull(profile);
      String values = Files.readString(Path.of("..", profile.valuesFile()));
      assertEquals(true, values.contains("cloud: " + name));
    }
  }

  @Test
  void terraformModulesAreNotApplied() throws Exception {
    for (String provider : new String[] {"gke", "eks", "aks"}) {
      String file = Files.readString(Path.of("..", "deploy", "terraform", provider, "main.tf"));
      assertEquals(true, file.contains("not applied"));
      assertFalse(file.contains("resource \""));
    }
  }
}
