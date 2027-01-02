package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Facade (GoF): logs and documentation -> role agents -> optional LLM lesson -> neuro rescore. */
public final class LearnLoop {
  private LearnLoop() {}

  public static List<String> observe(Map<String, String> flags) {
    String system = flags.getOrDefault("system", "system");
    Manual manual = ManualSources.open(flags, system).read();
    LogBook logs = LogSources.open(flags, system).read();
    AlignmentReport report = AlignMain.align(flags);
    List<String> lines = new ArrayList<>(AlignPublisher.publish(flags, report));
    AlignAgentCatalog catalog = new AlignAgentCatalog();
    AlignAgentCatalog.registerStandard(catalog);
    for (AlignAgent agent : catalog.all()) {
      lines.add(agent.note(manual, logs, report.findings()));
    }
    lines.addAll(neuroScore(flags));
    return lines;
  }

  public static List<String> teach(Map<String, String> flags) {
    List<String> lines = new ArrayList<>(observe(flags));
    AlignmentReport report = AlignMain.align(flags);
    lines.addAll(AlignMain.teach(flags, report));
    if (flags.get("teach-out") != null && !flags.get("teach-out").isBlank()) {
      lines.addAll(AlignTrainers.open(flags).retrain());
      List<String> scored = neuroScore(flags);
      lines.addAll(scored);
      recordCheckpoint(flags, scored);
    }
    return lines;
  }

  private static List<String> neuroScore(Map<String, String> flags) {
    String weights = flags.get("align-weights");
    String root = flags.get("neuro-root");
    String docs = flags.get("docs");
    String log = flags.get("log");
    if (weights == null || weights.isBlank() || root == null || root.isBlank()
        || docs == null || log == null || !java.nio.file.Files.isRegularFile(java.nio.file.Path.of(weights))) {
      return List.of();
    }
    float score = AlignScorers.open(flags).score(
        ManualSources.open(flags, flags.getOrDefault("system", "system")).read(),
        LogSources.open(flags, flags.getOrDefault("system", "system")).read());
    return List.of("neuro: " + score);
  }

  private static void recordCheckpoint(Map<String, String> flags, List<String> scored) {
    LearnCatalog catalog = LearnCatalogs.open(flags);
    String weights = flags.get("align-weights");
    if (catalog == null || weights == null || weights.isBlank()
        || !java.nio.file.Files.isRegularFile(java.nio.file.Path.of(weights))) {
      return;
    }
    Float score = null;
    if (!scored.isEmpty() && scored.get(0).startsWith("neuro: ")) {
      score = Float.parseFloat(scored.get(0).substring("neuro: ".length()).trim());
    }
    catalog.recordCheckpoint(flags.getOrDefault("system", "system"), weights, score, flags.get("teach-out"));
  }
}
