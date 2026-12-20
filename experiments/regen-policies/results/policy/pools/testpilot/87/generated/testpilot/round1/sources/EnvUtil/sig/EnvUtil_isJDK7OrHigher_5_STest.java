package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK7OrHigher_5_STest {

    @Test
    public void testIsJDK7OrHigher() {
        // The test environment for the kata runs on a modern JDK (>= 7),
        // so the method should return true.
        assertTrue("EnvUtil.isJDK7OrHigher() should be true on JDK 7 or higher", EnvUtil.isJDK7OrHigher());
    }
}
