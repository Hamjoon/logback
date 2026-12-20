package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK6OrHigher_4_SBTest {

    @Test
    public void testIsJDK6OrHigher() {
        // The current runtime used for the test suite is JDK 6 or higher,
        // therefore the method must return true.
        assertTrue("EnvUtil.isJDK6OrHigher() should be true on JDK 6+", EnvUtil.isJDK6OrHigher());
    }
}
