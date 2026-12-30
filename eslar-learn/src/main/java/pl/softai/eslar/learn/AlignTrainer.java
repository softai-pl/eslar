package pl.softai.eslar.learn;

import java.util.List;

/** Strategy (GoF): retrain the alignment head from stored lessons, or leave the head untouched. */
public interface AlignTrainer {
  List<String> retrain();
}
