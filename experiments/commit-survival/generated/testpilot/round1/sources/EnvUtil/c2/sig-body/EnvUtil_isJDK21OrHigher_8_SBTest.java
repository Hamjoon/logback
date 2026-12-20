package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_SBTest {

    /**
     * Verifies that {@link EnvUtil#isJDK21OrHigher()} returns {@code true}
     * exactly when the running JVM reports a major version of 21 or higher.
     *
     * The test derives the expected result by parsing {@code java.version}
     * using the same rules that {@code EnvUtil} applies internally.
     */
    @Test
    public void testIsJDK21OrHigher() {
        // Obtain the java version string, e.g. "21.0.1" or "1.8.0_292"
        String javaVersion = System.getProperty("java.version");
        assertNotNull("java.version system property must be set", javaVersion);

        // Determine the major version number.
        // For Java 9+ the version string starts with the major number.
        // For Java 8 and earlier it starts with "1.", and the major version is the second component.
        int major;
        if (javaVersion.startsWith("1.")) {
            // Legacy format: "1.<major>...."
            String[] parts = javaVersion.split("\\.");
            major = (parts.length > 1) ? parseIntSafe(parts[1]) : 0;
        } else {
            // Modern format: "<major>.<minor>..."
            String[] parts = javaVersion.split("\\.");
            major = parseIntSafe(parts[0]);
        }

        boolean expected = major >= 21;
        boolean actual = EnvUtil.isJDK21OrHigher();

        assertEquals(
                "EnvUtil.isJDK21OrHigher() should reflect the JVM major version (expected >=21: " + expected + ")",
                expected,
                actual);
    }

    /**
     * Parses an integer from a string, returning 0 if parsing fails.
     */
    private static int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
