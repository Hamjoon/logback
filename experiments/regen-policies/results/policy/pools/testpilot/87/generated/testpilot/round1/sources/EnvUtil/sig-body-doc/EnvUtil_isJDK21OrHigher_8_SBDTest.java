package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_SBDTest {

    @Test
    public void testIsJDK21OrHigher() {
        // Determine the expected result based on the current java.version system property.
        String version = System.getProperty("java.version");
        int major;

        if (version.startsWith("1.")) {
            // Java 8 and earlier have version strings like "1.8.0_292"
            String[] parts = version.split("\\.");
            major = Integer.parseInt(parts[1]);
        } else {
            // Java 9+ version strings start with the actual major version, e.g. "11.0.2", "21", "21.0.1"
            String[] parts = version.split("\\.");
            // The first part may contain additional build info after a dash, strip it.
            String majorPart = parts[0].split("-")[0];
            major = Integer.parseInt(majorPart);
        }

        boolean expected = major >= 21;
        boolean actual = EnvUtil.isJDK21OrHigher();

        assertEquals("EnvUtil.isJDK21OrHigher() returned an unexpected value for java.version=" + version,
                     expected, actual);
    }
}
