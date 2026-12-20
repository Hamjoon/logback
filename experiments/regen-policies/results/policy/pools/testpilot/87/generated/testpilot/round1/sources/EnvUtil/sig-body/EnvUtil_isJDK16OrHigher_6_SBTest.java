package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK16OrHigher_6_SBTest {

    @Test
    public void testIsJDK16OrHigher() {
        // Determine the expected result by parsing the current java.version system property.
        String javaVersion = System.getProperty("java.version");
        assertNotNull("java.version system property must be set", javaVersion);

        int major;
        // Java 8 and earlier use the format "1.x.0_yy"
        if (javaVersion.startsWith("1.")) {
            String[] parts = javaVersion.split("\\.");
            // parts[1] is the major version for legacy JDKs (e.g., "8" for 1.8.0_292)
            major = Integer.parseInt(parts[1]);
        } else {
            // Java 9+ uses the format "9.0.4", "11.0.13", "16.0.2", etc.
            String[] parts = javaVersion.split("\\.");
            major = Integer.parseInt(parts[0]);
        }

        boolean expected = major >= 16;

        // Call the method under test and compare with the expected value.
        boolean actual = EnvUtil.isJDK16OrHigher();

        assertEquals(
                "EnvUtil.isJDK16OrHigher() should reflect the actual JDK major version ("
                        + major + ")",
                expected,
                actual);
    }
}
