package pl.softai.eslar.common;

/**
 * Confirms a vendor SDK class is on the classpath. Loading a class is not a live call.
 */
public final class SdkPresence {
  private SdkPresence() {}

  public static void require(String className) {
    try {
      Class.forName(className);
    } catch (ClassNotFoundException missing) {
      throw new IllegalStateException("sdk class is not on the classpath: " + className, missing);
    }
  }
}
