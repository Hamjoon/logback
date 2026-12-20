package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJaninoAvailable_9_STest {

    @Test
    public void testIsJaninoAvailable() {
        // Determine the expected result by trying to load a known Janino class.
        boolean expected;
        try {
            Class.forName("org.codehaus.janino.SimpleCompiler");
            expected = true;
        } catch (ClassNotFoundException e) {
            expected = false;
        }

        // Call the method under test.
        boolean actual = EnvUtil.isJaninoAvailable();

        // Verify that the method reports the same availability as the class‑loader check.
        assertEquals("EnvUtil.isJaninoAvailable() should reflect Janino presence on the classpath",
                     expected, actual);
    }
}
