package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link EnvUtil#isJDK18OrHigher()}.
 */
public class EnvUtil_isJDK18OrHigher_7_SBTest {

    @Test
    public void testIsJDK18OrHigher() {
        // Preserve the original java.version system property so we can restore it later.
        String originalJavaVersion = System.getProperty("java.version");

        try {
            // Simulate a JDK 1.8 runtime – should be reported as JDK 18 or higher.
            System.setProperty("java.version", "1.8.0_292");
            assertTrue("JDK 1.8 should be considered 18 or higher", EnvUtil.isJDK18OrHigher());

            // Simulate a JDK 1.7 runtime – should NOT be reported as JDK 18 or higher.
            System.setProperty("java.version", "1.7.0_80");
            assertFalse("JDK 1.7 should NOT be considered 18 or higher", EnvUtil.isJDK18OrHigher());

            // Simulate a future JDK 18 runtime – should be reported as JDK 18 or higher.
            System.setProperty("java.version", "18.0.0");
            assertTrue("JDK 18 should be considered 18 or higher", EnvUtil.isJDK18OrHigher());

            // Simulate a JDK 17 runtime – should NOT be reported as JDK 18 or higher.
            System.setProperty("java.version", "17.0.2");
            assertFalse("JDK 17 should NOT be considered 18 or higher", EnvUtil.isJDK18OrHigher());

        } finally {
            // Restore the original property (or clear it if it was not set).
            if (originalJavaVersion != null) {
                System.setProperty("java.version", originalJavaVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
