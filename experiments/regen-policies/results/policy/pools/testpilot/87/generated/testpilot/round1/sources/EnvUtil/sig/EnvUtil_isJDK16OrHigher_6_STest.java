package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;

public class EnvUtil_isJDK16OrHigher_6_STest {

    @Test
    public void testIsJDK16OrHigher() {
        String originalVersion = System.getProperty("java.version");
        try {
            // version exactly 16 -> should be true
            System.setProperty("java.version", "16");
            assertTrue("JDK 16 should be reported as 16 or higher", EnvUtil.isJDK16OrHigher());

            // version 15.x -> should be false
            System.setProperty("java.version", "15.0.2");
            assertFalse("JDK 15 should be reported as lower than 16", EnvUtil.isJDK16OrHigher());

            // version 17.x -> should be true
            System.setProperty("java.version", "17.0.1");
            assertTrue("JDK 17 should be reported as 16 or higher", EnvUtil.isJDK16OrHigher());

            // old style version string (pre‑9) -> should be false
            System.setProperty("java.version", "1.8.0_292");
            assertFalse("Java 1.8 should be reported as lower than 16", EnvUtil.isJDK16OrHigher());
        } finally {
            // restore original property to avoid side‑effects for other tests
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
