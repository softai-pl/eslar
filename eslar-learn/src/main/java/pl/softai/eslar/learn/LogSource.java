package pl.softai.eslar.learn;

/** Strategy (GoF): load the observed logs of one analyzed system. */
public interface LogSource {
  LogBook read();
}
