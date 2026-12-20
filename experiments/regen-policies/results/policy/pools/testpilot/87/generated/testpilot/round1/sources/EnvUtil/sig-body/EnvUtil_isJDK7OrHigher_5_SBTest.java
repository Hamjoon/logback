package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK7OrHigher_5_SBTest {

    @Test
    public void testIsJDK7OrHigher() {
        // The test environment (the JDK used to run the tests) is expected to be JDK 7 or newer.
        // Therefore, EnvUtil.isJDK7OrHigher() should return true.
        assertTrue("EnvUtil.isJDK7OrHigher() should return true on JDK 7 or higher", EnvUtil.isJDK7OrHigher());
    }
}
