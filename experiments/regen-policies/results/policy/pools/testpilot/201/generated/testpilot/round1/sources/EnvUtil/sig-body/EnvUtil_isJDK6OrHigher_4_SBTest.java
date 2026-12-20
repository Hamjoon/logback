package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK6OrHigher_4_SBTest {

    @Test
    public void testIsJDK6OrHigher() {
        // The current runtime should be JDK 6 or higher (most CI environments run on JDK 8+).
        // Verify that the utility method reports this correctly.
        boolean result = EnvUtil.isJDK6OrHigher();
        assertTrue("EnvUtil.isJDK6OrHigher() should return true on JDK 6 or higher", result);
    }
}
