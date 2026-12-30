package pl.softai.eslar.learn;

/** Null Object: the operator supplied logs and no documentation. */
public final class MissingManual implements ManualSource {
  private final String system;

  public MissingManual(String system) {
    this.system = system;
  }

  @Override
  public Manual read() {
    return new Manual(system, "", java.util.List.of());
  }
}
