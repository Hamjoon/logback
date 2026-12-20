package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK5_3_STest {

    @Test
    public void testIsJDK5() {
        // Determine the expected result based on the actual JVM version.
        // JDK 5 reports a version string that starts with "1.5".
        String javaVersion = System.getProperty("java.version");
        boolean expected = javaVersion != null && javaVersion.startsWith("1.5");

        boolean actual = EnvUtil.isJDK5();

        assertEquals(
                "EnvUtil.isJDK5() returned an unexpected value for Java version " + javaVersion,
                expected,
                actual);
    }
}
