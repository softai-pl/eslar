package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Factory Method catalog: operator, Janusz/Ollama, Grok, Claude, OpenAI, Antigravity. */
public final class TeacherCatalog {
  @FunctionalInterface
  public interface Factory {
    LessonTeacher open(Map<String, String> flags);
  }

  private record Entry(String name, Factory factory) {}

  private final List<Entry> entries = new ArrayList<>();

  public void add(String name, Factory factory) {
    entries.add(new Entry(name, factory));
  }

  public List<String> names() {
    List<String> names = new ArrayList<>();
    for (Entry entry : entries) {
      names.add(entry.name());
    }
    return names;
  }

  public LessonTeacher open(String name, Map<String, String> flags) {
    for (Entry entry : entries) {
      if (entry.name().equals(name)) {
        return entry.factory().open(flags);
      }
    }
    throw new IllegalArgumentException("unknown teacher: " + name);
  }

  public static void registerStandard(TeacherCatalog catalog) {
    catalog.add("operator", flags -> new OperatorTeacher());
    catalog.add("janusz", flags -> new JanuszTeacher(
        flags.getOrDefault("teacher-url", "http://127.0.0.1:11434/api/chat"),
        flags.getOrDefault("teacher-model", "qwen2.5:7b")));
    catalog.add("grok", flags -> linked("grok", flags, () -> new GrokTeacher(
        flags.getOrDefault("teacher-url", "https://api.x.ai/v1/chat/completions"),
        flags.getOrDefault("teacher-model", "grok-2"),
        token(flags))));
    catalog.add("claude", flags -> linked("claude", flags, () -> new ClaudeTeacher(
        flags.getOrDefault("teacher-url", "https://api.anthropic.com/v1/messages"),
        flags.getOrDefault("teacher-model", "claude-3-5-sonnet-latest"),
        token(flags))));
    catalog.add("openai", flags -> linked("openai", flags, () -> new OpenAiTeacher(
        flags.getOrDefault("teacher-url", "https://api.openai.com/v1/chat/completions"),
        flags.getOrDefault("teacher-model", "gpt-4.1"),
        token(flags))));
    catalog.add("antigravity", flags -> {
      String url = flags.get("teacher-url");
      if (url == null || url.isBlank() || token(flags).isBlank()) {
        return new UnlinkedTeacher("antigravity");
      }
      return new AntigravityTeacher(url, flags.getOrDefault("teacher-model", "antigravity"), token(flags));
    });
  }

  private static LessonTeacher linked(String name, Map<String, String> flags, java.util.function.Supplier<LessonTeacher> factory) {
    if (token(flags).isBlank()) {
      return new UnlinkedTeacher(name);
    }
    return factory.get();
  }

  private static String token(Map<String, String> flags) {
    String token = flags.get("teacher-token");
    return token == null ? "" : token;
  }
}
