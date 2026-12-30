package pl.softai.eslar.learn;

import java.util.List;

/** Strategy (GoF): one role reads the gap report between logs and documentation. */
public interface AlignAgent {
  String role();

  String note(Manual manual, LogBook logs, List<Finding> findings);
}
