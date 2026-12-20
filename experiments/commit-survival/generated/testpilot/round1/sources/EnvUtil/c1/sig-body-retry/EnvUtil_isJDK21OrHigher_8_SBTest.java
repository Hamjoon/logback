package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link EnvUtil#isJDK21OrHigher()}.
 *
 * The test temporarily overrides the {@code java.version} system property to
 * simulate different JDK versions. The original value is restored after the
 * test to avoid side‑effects on other tests.
 */
public class EnvUtil_isJDK21OrHigher_8_SBTest {

    @Test
    public void testIsJDK21OrHigher() {
        // Preserve the original value so we can restore it later.
        String originalJavaVersion = System.getProperty("java.version");
        try {
            // Simulate a JDK‑21 version string.
            System.setProperty("java.version", "21.0.0");
            assertTrue("Expected true for JDK 21 version string", EnvUtil.isJDK21OrHigher());

            // Simulate a JDK‑20 version string.
            System.setProperty("java.version", "20.0.0");
            assertFalse("Expected false for JDK 20 version string", EnvUtil.isJDK21OrHigher());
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
