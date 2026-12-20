package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests for {@link EnvUtil#isJDK16OrHigher()}.
 *
 * The public method caches its result at class‑initialisation time, therefore
 * this test invokes the private helper {@code isJDK16OrHigher0()} via reflection
 * after temporarily changing the {@code java.version} system property.
 */
public class EnvUtil_isJDK16OrHigher_6_STest {

    @Test
    public void testIsJDK16OrHigher() throws Exception {
        // Preserve the original property so we can restore it after the test.
        String originalVersion = System.getProperty("java.version");

        try {
            // -----------------------------------------------------------------
            // Scenario 1: JDK version lower than 16 → should return false.
            // -----------------------------------------------------------------
            System.setProperty("java.version", "15.0.2");
            Method privateMethod = EnvUtil.class.getDeclaredMethod("isJDK16OrHigher0");
            privateMethod.setAccessible(true);
            boolean resultLow = (Boolean) privateMethod.invoke(null);
            assertFalse("JDK 15 should not be considered 16 or higher", resultLow);

            // -----------------------------------------------------------------
            // Scenario 2: JDK version exactly 16 → should return true.
            // -----------------------------------------------------------------
            System.setProperty("java.version", "16.0.0");
            boolean resultExact = (Boolean) privateMethod.invoke(null);
            assertTrue("JDK 16 should be considered 16 or higher", resultExact);

            // -----------------------------------------------------------------
            // Scenario 3: JDK version higher than 16 (e.g., 17) → should return true.
            // -----------------------------------------------------------------
            System.setProperty("java.version", "17.0.1");
            boolean resultHigh = (Boolean) privateMethod.invoke(null);
            assertTrue("JDK 17 should be considered 16 or higher", resultHigh);
        } finally {
            // Restore the original property (or clear it if it was not set).
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
