package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJaninoAvailable_9_SBTest {

    @Test
    public void testIsJaninoAvailable() {
        // Determine the expected result by trying to load the class directly
        ClassLoader classLoader = EnvUtil.class.getClassLoader();
        boolean expected;
        try {
            classLoader.loadClass("org.codehaus.janino.ScriptEvaluator");
            expected = true;
        } catch (ClassNotFoundException e) {
            expected = false;
        }

        // Invoke the method under test
        boolean actual = EnvUtil.isJaninoAvailable();

        // Verify that the method returns the same result as the direct load attempt
        assertEquals("EnvUtil.isJaninoAvailable() should reflect the presence of Janino on the classpath",
                     expected, actual);
    }
}
