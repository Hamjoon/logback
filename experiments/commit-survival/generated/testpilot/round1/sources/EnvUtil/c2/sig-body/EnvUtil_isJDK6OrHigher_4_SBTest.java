package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK6OrHigher_4_SBTest {

    @Test
    public void testIsJDK6OrHigher() {
        // The test suite runs on a JDK version that is at least 6.
        // EnvUtil.isJDK6OrHigher() should therefore return true.
        boolean result = EnvUtil.isJDK6OrHigher();
        assertTrue("EnvUtil.isJDK6OrHigher() should be true on JDK 6 or newer", result);
    }
}
