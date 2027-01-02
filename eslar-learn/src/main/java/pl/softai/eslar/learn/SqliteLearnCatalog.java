package pl.softai.eslar.learn;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/** SQLite ledger for local lessons and neuro checkpoints. Weight bytes stay in the checkpoint file. */
public final class SqliteLearnCatalog implements LearnCatalog {
  private final Path path;

  public SqliteLearnCatalog(Path path) {
    this.path = path;
    open();
  }

  @Override
  public void recordLesson(String system, Manual manual, LogBook logs, Lesson lesson) {
    try (Connection connection = connect();
        PreparedStatement insert = connection.prepareStatement(
            "INSERT INTO lessons(created_at, system, teacher, label, note, supplement, docs, logs) VALUES (?,?,?,?,?,?,?,?)")) {
      insert.setString(1, Instant.now().toString());
      insert.setString(2, system);
      insert.setString(3, lesson.teacher());
      insert.setFloat(4, lesson.label());
      insert.setString(5, lesson.note());
      insert.setString(6, lesson.supplement());
      insert.setString(7, manual.text());
      insert.setString(8, logs.text());
      insert.executeUpdate();
    } catch (Exception failed) {
      throw new IllegalStateException("learn catalog failed: " + path + ": " + failed.getMessage(), failed);
    }
  }

  @Override
  public void recordCheckpoint(String system, String weights, Float score, String lessons) {
    try (Connection connection = connect();
        PreparedStatement insert = connection.prepareStatement(
            "INSERT INTO checkpoints(created_at, system, weights, score, lessons) VALUES (?,?,?,?,?)")) {
      insert.setString(1, Instant.now().toString());
      insert.setString(2, system);
      insert.setString(3, weights);
      if (score == null) {
        insert.setObject(4, null);
      } else {
        insert.setFloat(4, score);
      }
      insert.setString(5, lessons);
      insert.executeUpdate();
    } catch (Exception failed) {
      throw new IllegalStateException("learn catalog failed: " + path + ": " + failed.getMessage(), failed);
    }
  }

  @Override
  public List<String> recentLessons(int limit) {
    List<String> lines = new ArrayList<>();
    try (Connection connection = connect();
        PreparedStatement query = connection.prepareStatement(
            "SELECT created_at, teacher, label, supplement FROM lessons ORDER BY id DESC LIMIT ?")) {
      query.setInt(1, limit);
      try (ResultSet rows = query.executeQuery()) {
        while (rows.next()) {
          lines.add(rows.getString("created_at") + " | " + rows.getString("teacher")
              + " | " + rows.getFloat("label") + " | " + rows.getString("supplement"));
        }
      }
    } catch (Exception failed) {
      throw new IllegalStateException("learn catalog failed: " + path + ": " + failed.getMessage(), failed);
    }
    return lines;
  }

  private void open() {
    try {
      Path parent = path.getParent();
      if (parent != null) {
        Files.createDirectories(parent);
      }
      try (Connection connection = connect(); Statement statement = connection.createStatement()) {
        statement.executeUpdate(
            "CREATE TABLE IF NOT EXISTS lessons ("
                + "id INTEGER PRIMARY KEY, created_at TEXT NOT NULL, system TEXT NOT NULL, "
                + "teacher TEXT NOT NULL, label REAL NOT NULL, note TEXT NOT NULL, "
                + "supplement TEXT NOT NULL, docs TEXT NOT NULL, logs TEXT NOT NULL)");
        statement.executeUpdate(
            "CREATE TABLE IF NOT EXISTS checkpoints ("
                + "id INTEGER PRIMARY KEY, created_at TEXT NOT NULL, system TEXT NOT NULL, "
                + "weights TEXT NOT NULL, score REAL, lessons TEXT)");
      }
    } catch (Exception failed) {
      throw new IllegalStateException("learn catalog failed: " + path + ": " + failed.getMessage(), failed);
    }
  }

  private Connection connect() throws Exception {
    Class.forName("org.sqlite.JDBC");
    return DriverManager.getConnection("jdbc:sqlite:" + path.toAbsolutePath());
  }
}
