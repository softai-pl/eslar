package pl.softai.eslar.learn;

import java.util.List;

/** Strategy (GoF): one kind of mismatch between a manual and a log book. */
public interface GapDetector {
  List<Finding> detect(Manual manual, LogBook logs);
}
