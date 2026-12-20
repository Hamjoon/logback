package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK16OrHigher_6_SBTest {

    @Test
    public void testIsJDK16OrHigher() {
        // Determine the expected result by parsing the java.version system property.
        String version = System.getProperty("java.version");
        boolean expected = isVersionAtLeast(version, 16);

        // Call the method under test.
        boolean actual = EnvUtil.isJDK16OrHigher();

        // Verify that the method returns the expected value.
        assertEquals("EnvUtil.isJDK16OrHigher() should match the parsed java version", expected, actual);
    }

    /**
     * Returns true if the supplied Java version string represents a version
     * that is at least the supplied major version.
     *
     * The version string can be in the old format (e.g. "1.8.0_292")
     * or the new format (e.g. "11.0.13", "16", "17.0.2").
     */
    private static boolean isVersionAtLeast(String version, int requiredMajor) {
        if (version == null || version.isEmpty()) {
            return false;
        }

        // Split on non‑digit characters to extract numeric components.
        String[] parts = version.split("[^0-9]+");
        if (parts.length == 0) {
            return false;
        }

        int major;
        try {
            // For the legacy "1.x" scheme, the actual major version is the second component.
            if (parts[0].equals("1") && parts.length > 1) {
                major = Integer.parseInt(parts[1]);
            } else {
                major = Integer.parseInt(parts[0]);
            }
        } catch (NumberFormatException e) {
            // If parsing fails, be conservative and assume the version is not high enough.
            return false;
        }

        return major >= requiredMajor;
    }
}
