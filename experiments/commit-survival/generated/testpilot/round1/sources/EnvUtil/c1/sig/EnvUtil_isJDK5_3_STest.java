package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK5_3_STest {

    @Test
    public void testIsJDK5() {
        // Determine the expected result based on the current JVM version string.
        String javaVersion = System.getProperty("java.version");
        boolean expected = javaVersion != null && javaVersion.startsWith("1.5");

        // EnvUtil.isJDK5() should return the same value that was computed at class‑initialisation time.
        assertEquals("EnvUtil.isJDK5() did not match the expected value derived from java.version",
                     expected, EnvUtil.isJDK5());
    }
}
