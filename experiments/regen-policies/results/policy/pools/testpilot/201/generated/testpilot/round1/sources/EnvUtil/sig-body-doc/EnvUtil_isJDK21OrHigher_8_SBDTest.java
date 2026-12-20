package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_SBDTest {

    /**
     * Verify that {@link EnvUtil#isJDK21OrHigher()} returns the same result as a
     * direct inspection of the {@code java.version} system property.
     */
    @Test
    public void testIsJDK21OrHigher() {
        // Determine the expected result by parsing the java.version system property.
        String version = System.getProperty("java.version");
        assertNotNull("java.version system property must be defined", version);

        int major;
        if (version.startsWith("1.")) {
            // Legacy version string, e.g. "1.8.0_292"
            String[] parts = version.split("\\.");
            // parts[0] = "1", parts[1] = "8"
            major = Integer.parseInt(parts[1]);
        } else {
            // Modern version string, e.g. "21.0.1"
            String[] parts = version.split("\\.");
            // parts[0] = "21"
            major = Integer.parseInt(parts[0]);
        }

        boolean expected = major >= 21;

        // Call the method under test.
        boolean actual = EnvUtil.isJDK21OrHigher();

        // Assert that the method's result matches the expectation derived from the version string.
        assertEquals(
                "EnvUtil.isJDK21OrHigher() should reflect the major JDK version parsed from java.version",
                expected,
                actual);
    }
}
