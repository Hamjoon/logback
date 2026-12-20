package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_SDTest {

    @Test
    public void testIsJDK21OrHigher() {
        // Determine the expected result based on the current runtime JDK version.
        // Runtime.version() is available since Java 9.
        int majorVersion = Runtime.version().feature(); // e.g., 21 for JDK 21
        boolean expected = majorVersion >= 21;

        // Call the method under test.
        boolean actual = EnvUtil.isJDK21OrHigher();

        // Verify that the method returns the expected value.
        assertEquals("EnvUtil.isJDK21OrHigher() should reflect the current JDK version",
                     expected, actual);
    }
}
