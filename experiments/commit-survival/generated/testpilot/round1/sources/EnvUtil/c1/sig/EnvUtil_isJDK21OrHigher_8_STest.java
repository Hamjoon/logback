package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_STest {

    @Test
    public void testIsJDK21OrHigher() {
        // Determine the expected result based on the current runtime's major version.
        int majorVersion = Runtime.version().feature(); // e.g., 17, 21, etc.
        boolean expected = majorVersion >= 21;

        // Invoke the method under test.
        boolean actual = EnvUtil.isJDK21OrHigher();

        // Verify that the method's result matches the expectation.
        assertEquals("EnvUtil.isJDK21OrHigher() should reflect the current JDK major version",
                     expected, actual);
    }
}
