package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJaninoAvailable_9_SBTest {

    @Test
    public void testIsJaninoAvailable() {
        // In the standard Logback test environment Janino is a transitive dependency,
        // therefore the class org.codehaus.janino.ScriptEvaluator should be loadable.
        boolean available = EnvUtil.isJaninoAvailable();
        assertTrue("Janino should be available on the classpath", available);
    }
}
