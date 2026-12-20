package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_STest {

    @Test
    public void testIsJDK21OrHigher() {
        // Determine the expected result by parsing the current java.version system property.
        String version = System.getProperty("java.version");
        int major;
        if (version.startsWith("1.")) {
            // Old style version strings, e.g. "1.8.0_292"
            String[] parts = version.split("\\.");
            major = Integer.parseInt(parts[1]);
        } else {
            // New style version strings, e.g. "21.0.1"
            String[] parts = version.split("\\.");
            major = Integer.parseInt(parts[0]);
        }
        boolean expected = major >= 21;

        // Verify that EnvUtil reports the same result.
        assertEquals("EnvUtil.isJDK21OrHigher() should match the parsed java version", 
                     expected, EnvUtil.isJDK21OrHigher());
    }
}
