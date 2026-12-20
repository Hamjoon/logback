package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJaninoAvailable_9_STest {

    @Test
    public void testIsJaninoAvailable() {
        // EnvUtil.isJaninoAvailable() checks whether the Janino compiler classes are
        // present on the runtime classpath. Logback core depends on Janino, so in a
        // correctly built test environment the method should return true.
        boolean janinoAvailable = EnvUtil.isJaninoAvailable();
        assertTrue("Janino should be available on the classpath", janinoAvailable);
    }
}
