package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK21OrHigher_8_SDTest {

    @Test
    public void testIsJDK21OrHigher() {
        // Determine the expected result using the official Runtime API.
        int javaFeature = Runtime.version().feature(); // e.g., 17, 21, etc.
        boolean expected = javaFeature >= 21;

        // The method under test should return the same value.
        boolean actual = EnvUtil.isJDK21OrHigher();

        assertEquals("EnvUtil.isJDK21OrHigher() should reflect the current JDK version",
                     expected, actual);
    }
}
