package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK7OrHigher_5_SBTest {

    @Test
    public void testIsJDK7OrHigher() {
        // Determine the expected result based on the current java.version system property.
        String version = System.getProperty("java.version");
        int major;

        if (version.startsWith("1.")) {
            // Versions like "1.6.0_45", "1.7.0_80", "1.8.0_292"
            String[] parts = version.split("\\.");
            // parts[0] = "1", parts[1] = "6" / "7" / "8"
            major = Integer.parseInt(parts[1]);
        } else {
            // Versions like "9.0.4", "11.0.12", "17.0.2"
            String[] parts = version.split("\\.");
            major = Integer.parseInt(parts[0]);
        }

        boolean expected = major >= 7;
        assertEquals("EnvUtil.isJDK7OrHigher() should reflect the actual JDK version",
                     expected, EnvUtil.isJDK7OrHigher());
    }
}
