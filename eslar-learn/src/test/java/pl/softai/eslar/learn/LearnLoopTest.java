package pl.softai.eslar.learn;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LearnLoopTest {
  @TempDir Path workspace;

  @Test
  void agentsReadGapsThenNeuroRetrainsFromTheLesson() throws Exception {
    Path docs = workspace.resolve("manual.md");
    Path log = workspace.resolve("node.log");
    Path lessons = workspace.resolve("lessons.tsv");
    Path weights = workspace.resolve("align.weights");
    Files.writeString(docs, "`querier` answers reads. `ingester` writes chunks. Errors go to the operator.\n", StandardCharsets.UTF_8);
    Files.writeString(log, "querier ready\ncompactor disk full error\n", StandardCharsets.UTF_8);
    Map<String, String> flags = new HashMap<>();
    flags.put("system", "loki");
    flags.put("docs", docs.toString());
    flags.put("log", log.toString());
    flags.put("itsm", "jira");
    List<String> observed = LearnLoop.observe(flags);
    assertTrue(observed.stream().anyMatch(line -> line.equals("architect: ingester")), String.join(" | ", observed));
    assertTrue(observed.stream().anyMatch(line -> line.contains("developer: compactor")), String.join(" | ", observed));
    flags.put("teacher", "operator");
    flags.put("note", "compactor writes chunks and must be documented");
    flags.put("label", "0.2");
    flags.put("teach-out", lessons.toString());
    flags.put("neuro-root", Path.of("..", "eslar-neuro").toAbsolutePath().normalize().toString());
    flags.put("align-weights", weights.toString());
    flags.put("learn-db", workspace.resolve("learn.sqlite").toString());
    List<String> taught = LearnLoop.teach(flags);
    assertTrue(taught.stream().anyMatch(line -> line.startsWith("lesson: operator")));
    assertTrue(taught.stream().anyMatch(line -> line.startsWith("neuro: retrained")));
    assertTrue(taught.stream().anyMatch(line -> line.startsWith("neuro: 0.") || line.startsWith("neuro: 1.")));
    assertTrue(taught.stream().anyMatch(line -> line.equals("catalog: lesson stored")));
    assertTrue(Files.isRegularFile(weights));
    assertTrue(Files.isRegularFile(workspace.resolve("learn.sqlite")));
    assertTrue(new SqliteLearnCatalog(workspace.resolve("learn.sqlite")).recentLessons(3).stream()
        .anyMatch(line -> line.contains("compactor")));
  }
}
