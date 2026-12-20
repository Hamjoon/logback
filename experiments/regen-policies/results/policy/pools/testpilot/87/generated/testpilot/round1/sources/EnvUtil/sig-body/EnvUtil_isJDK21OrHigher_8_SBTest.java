package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_SBTest {

    @Test
    public void testIsJDK21OrHigher() {
        // Determine the expected result based on the runtime JDK version.
        // Runtime.version() is available since Java 9.
        int currentFeature;
        try {
            currentFeature = Runtime.version().feature();
        } catch (Throwable t) {
            // Fallback for very old JDKs (unlikely in modern test environments)
            String version = System.getProperty("java.version");
            // Extract the leading number before the first dot (e.g., "1.8" -> 8, "11.0.2" -> 11)
            if (version.startsWith("1.")) {
                currentFeature = Integer.parseInt(version.split("\\.")[1]);
            } else {
                currentFeature = Integer.parseInt(version.split("\\.")[0]);
            }
        }

        boolean expected = currentFeature >= 21;
        boolean actual = EnvUtil.isJDK21OrHigher();

        assertEquals("EnvUtil.isJDK21OrHigher() should reflect the current JDK version", expected, actual);
    }
}
