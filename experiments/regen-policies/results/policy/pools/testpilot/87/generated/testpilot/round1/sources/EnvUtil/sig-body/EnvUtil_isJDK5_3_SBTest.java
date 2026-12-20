package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK5_3_SBTest {

    @Test
    public void testIsJDK5() {
        // EnvUtil.isJDK5() delegates to isJDK_N_OrHigher(5).
        // The test environment (any modern JDK) is guaranteed to be JDK 5 or newer,
        // therefore the method must return true.
        boolean firstCall = EnvUtil.isJDK5();
        assertTrue("EnvUtil.isJDK5() should return true on JDK >= 5", firstCall);

        // Re‑invoke to ensure the result is stable and not dependent on side‑effects.
        boolean secondCall = EnvUtil.isJDK5();
        assertEquals("EnvUtil.isJDK5() should be idempotent", firstCall, secondCall);
    }
}
