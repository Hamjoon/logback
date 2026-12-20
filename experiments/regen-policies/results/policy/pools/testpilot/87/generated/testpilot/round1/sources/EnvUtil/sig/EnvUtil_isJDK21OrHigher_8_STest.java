package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_STest {

    @Test
    public void testIsJDK21OrHigher() {
        // Determine the expected result based on the running JVM version.
        // Runtime.version().feature() returns the major version (e.g., 8, 11, 17, 21, …)
        int majorVersion = Runtime.version().feature();
        boolean expected = majorVersion >= 21;

        // Call the method under test.
        boolean actual = EnvUtil.isJDK21OrHigher();

        // Verify that the method reports the correct result.
        assertEquals(
                "EnvUtil.isJDK21OrHigher() should return " + expected + " for JVM version " + majorVersion,
                expected,
                actual);
    }
}
