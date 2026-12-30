package pl.softai.eslar.learn;

import java.util.ArrayList;
import java.util.List;

/** Command (GoF): manual + logs -> gap findings -> ticket drafts. */
public final class AlignRun {
  private final AlignmentScorer scorer;

  public AlignRun(AlignmentScorer scorer) {
    if (scorer == null) {
      throw new IllegalArgumentException("scorer is required");
    }
    this.scorer = scorer;
  }

  public AlignmentReport execute(ManualSource manuals, LogSource logs, String adapter) {
    Manual manual = manuals.read();
    LogBook book = logs.read();
    DetectorCatalog catalog = new DetectorCatalog();
    DetectorCatalog.registerStandard(catalog);
    List<Finding> findings = new ArrayList<>();
    for (GapDetector detector : catalog.all()) {
      findings.addAll(detector.detect(manual, book));
    }
    return new AlignmentReport(scorer.score(manual, book), findings, TicketFactory.draft(adapter, manual, findings));
  }
}
