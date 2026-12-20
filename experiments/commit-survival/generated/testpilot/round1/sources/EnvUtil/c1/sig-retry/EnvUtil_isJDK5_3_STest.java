package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK5_3_STest {

    @Test
    public void testIsJDK5() {
        // Determine the expected result based on the current JVM version string.
        String javaVersion = System.getProperty("java.version");
        boolean expected = isAtLeastJDK5(javaVersion);

        // EnvUtil.isJDK5() should return the same value that was computed at class‑initialisation time.
        assertEquals(
                "EnvUtil.isJDK5() did not match the expected value derived from java.version",
                expected,
                EnvUtil.isJDK5()
        );
    }

    /**
     * Returns {@code true} if the supplied Java version string represents JDK 5 or any later version.
     *
     * <p>The logic mirrors what {@code EnvUtil.isJDK5()} does internally:
     * <ul>
     *   <li>Versions that start with {@code "1."} are parsed for the minor version
     *       (e.g. {@code "1.5", "1.6", "1.8"}).  JDK 5 corresponds to a minor version
     *       of {@code 5} or greater.</li>
     *   <li>All version strings that do not start with {@code "1."} (Java 9+,
     *       e.g. {@code "9", "11.0.2", "17"}) are newer than JDK 5, so they are
     *       considered {@code true}.</li>
     * </ul>
     *
     * @param version the value of {@code System.getProperty("java.version")}
     * @return {@code true} if the version is JDK 5 or newer, {@code false} otherwise
     */
    private static boolean isAtLeastJDK5(String version) {
        if (version == null) {
            return false;
        }

        // Old style version strings: "1.x.y_zz"
        if (version.startsWith("1.")) {
            String[] parts = version.split("\\.");
            if (parts.length >= 2) {
                try {
                    int minor = Integer.parseInt(parts[1]);
                    return minor >= 5;
                } catch (NumberFormatException ignored) {
                    // fall through to default false
                }
            }
            return false;
        }

        // New style version strings (Java 9+): "9", "11.0.2", "17", etc.
        // These are all newer than JDK 5.
        return true;
    }
}
