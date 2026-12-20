package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJaninoAvailable_9_SBTest {

    @Test
    public void testIsJaninoAvailable() {
        // Determine the expected result by trying to load the Janino class directly
        boolean expected;
        try {
            // Use the same class loader that EnvUtil uses for a fair comparison
            ClassLoader cl = EnvUtil.class.getClassLoader();
            cl.loadClass("org.codehaus.janino.ScriptEvaluator");
            expected = true;
        } catch (ClassNotFoundException e) {
            expected = false;
        }

        // Invoke the method under test
        boolean actual = EnvUtil.isJaninoAvailable();

        // Verify that the method returns the same result as the direct class‑loading attempt
        assertEquals("EnvUtil.isJaninoAvailable() should reflect Janino availability", expected, actual);
    }
}
