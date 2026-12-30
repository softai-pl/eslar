package pl.softai.eslar.brain;

import java.util.List;

/** Strategy (GoF): print Consensus notes, or print them and sync one ITSM adapter. */
public interface ReviewSink {
  List<String> publish(List<String> notes);
}
