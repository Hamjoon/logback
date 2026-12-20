package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK18OrHigher_7_STest {

    @Test
    public void testIsJDK18OrHigher() {
        // The test environment (JUnit execution) runs on a JDK that is
        // 1.8 or newer (e.g., JDK 11, 17, 21, etc.). Therefore the method
        // should return true. If it returns false, the implementation is
        // incorrect for modern JDKs.
        boolean result = EnvUtil.isJDK18OrHigher();
        assertTrue("EnvUtil.isJDK18OrHigher() should return true on JDK 1.8 or higher", result);
    }
}
