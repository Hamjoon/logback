package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_SDTest {

    /**
     * Verify that {@link EnvUtil#isJDK21OrHigher()} returns the same result as a
     * straightforward parsing of {@code java.version}. This makes the test
     * independent of the actual JDK the test suite runs on.
     */
    @Test
    public void testIsJDK21OrHigher() {
        // Obtain the runtime java version string.
        String javaVersion = System.getProperty("java.version");
        assertNotNull("java.version system property must be set", javaVersion);

        // Compute the expected result by parsing the version string.
        int major = extractMajorVersion(javaVersion);
        boolean expected = major >= 21;

        // Compare with the method under test.
        boolean actual = EnvUtil.isJDK21OrHigher();
        assertEquals(
                "EnvUtil.isJDK21OrHigher() should reflect the major version parsed from java.version (" + javaVersion + ")",
                expected,
                actual);
    }

    /**
     * Extracts the major version number from a {@code java.version} string.
     * <p>
     * JDK version strings have two main formats:
     * <ul>
     *   <li>Legacy (pre‑9): {@code 1.<major>.0_...} – the real major version is the second token.</li>
     *   <li>Modern (9+): {@code <major>[.<minor>][.<security>][_...]} – the major version is the first token.</li>
     * </ul>
     *
     * @param version the raw {@code java.version} string
     * @return the numeric major version, or {@code -1} if it cannot be parsed
     */
    private static int extractMajorVersion(String version) {
        if (version == null || version.isEmpty()) {
            return -1;
        }
        // Split on both '.' and '_' to cover all separators.
        String[] parts = version.split("[._]");
        if (parts.length == 0) {
            return -1;
        }

        try {
            // Legacy format starts with "1."
            if (parts[0].equals("1") && parts.length > 1) {
                return Integer.parseInt(parts[1]);
            }
            // Modern format: first token is the major version.
            return Integer.parseInt(parts[0]);
        } catch (NumberFormatException e) {
            // If parsing fails, indicate an unparsable version.
            return -1;
        }
    }
}
