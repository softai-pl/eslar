package pl.softai.eslar.gateway;

import java.util.ArrayList;
import java.util.List;

/** Reports which local compose ports answer. Does not start Docker or apply Terraform. */
final class ClusterProbe {
  private ClusterProbe() {}

  static String report() {
    List<String> up = new ArrayList<>();
    probe(up, "neo4j", "127.0.0.1:7687");
    probe(up, "postgres", "127.0.0.1:5432");
    probe(up, "kafka", "127.0.0.1:9092");
    probe(up, "otel", "127.0.0.1:4317");
    if (up.isEmpty()) {
      return "not listening";
    }
    return String.join(", ", up);
  }

  private static void probe(List<String> up, String name, String listen) {
    if (!"not listening".equals(ListenProbe.report(listen))) {
      up.add(name);
    }
  }
}
