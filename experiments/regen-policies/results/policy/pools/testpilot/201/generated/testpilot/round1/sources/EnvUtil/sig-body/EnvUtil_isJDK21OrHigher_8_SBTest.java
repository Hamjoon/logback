package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_SBTest {

    @Test
    public void testIsJDK21OrHigher() {
        // Determine the major Java version from the system property
        String version = System.getProperty("java.version");
        int major = parseMajorVersion(version);

        // Expected result according to the JDK version
        boolean expected = major >= 21;

        // Actual result from the method under test
        boolean actual = EnvUtil.isJDK21OrHigher();

        // Verify that the method reports the correct result
        assertEquals("EnvUtil.isJDK21OrHigher() returned an unexpected value for Java version " + version,
                     expected, actual);
    }

    /**
     * Parses the major version number from a java.version string.
     * Handles both legacy (1.x) and modern version schemes.
     *
     * @param version the java.version system property
     * @return the major version as an integer
     */
    private int parseMajorVersion(String version) {
        if (version == null || version.isEmpty()) {
            // Fallback to a safe default; the test will likely fail, which is acceptable.
            return 0;
        }
        // Legacy format: "1.8.0_292" -> major = 8
        if (version.startsWith("1.")) {
            String[] parts = version.split("\\.");
            if (parts.length >= 2) {
                try {
                    return Integer.parseInt(parts[1]);
                } catch (NumberFormatException ignored) {
                }
            }
        } else {
            // Modern format: "21.0.1", "17", "11.0.20" -> major = first token before dot
            String[] parts = version.split("\\.");
            try {
                return Integer.parseInt(parts[0]);
            } catch (NumberFormatException ignored) {
            }
        }
        // If parsing fails, return 0 to make the test fail clearly.
        return 0;
    }
}
