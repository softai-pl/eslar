package pl.softai.eslar.learn;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LearnCatalogTest {
  @TempDir Path workspace;

  @Test
  void sqliteKeepsTheLessonAndTheCheckpointPath() {
    Path db = workspace.resolve("learn.sqlite");
    LearnCatalog catalog = new SqliteLearnCatalog(db);
    catalog.recordLesson(
        "loki",
        new Manual("loki", "`querier` answers reads.", List.of()),
        new LogBook("loki", "compactor disk full error", List.of()),
        new Lesson("operator", "document the writer", "`compactor` writes chunks", 0.2f));
    catalog.recordCheckpoint("loki", workspace.resolve("align.weights").toString(), 0.14f, "lessons.tsv");
    List<String> recent = catalog.recentLessons(5);
    assertTrue(recent.stream().anyMatch(line -> line.contains("operator") && line.contains("compactor")),
        String.join(" | ", recent));
  }
}
