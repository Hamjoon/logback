package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK6OrHigher_4_STest {

    @Test
    public void testIsJDK6OrHigher() {
        // The test environment for the kata runs on a JDK version that is
        // definitely 6 or higher (e.g., JDK 8, 11, 17, …). Therefore the
        // method should return true.
        boolean result = EnvUtil.isJDK6OrHigher();
        assertTrue("EnvUtil.isJDK6OrHigher() should return true on JDK 6 or higher", result);
    }
}
