package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Properties;

/**
 * Tests for {@link EnvUtil#isJDK16OrHigher()}.
 *
 * The test temporarily overrides the {@code java.version} system property
 * to simulate different JDK versions. It restores the original value after
 * execution to avoid side‑effects on other tests.
 */
public class EnvUtil_isJDK16OrHigher_6_STest {

    @Test
    public void testIsJDK16OrHigher() {
        // Preserve the original java.version value
        String originalVersion = System.getProperty("java.version");

        try {
            // Simulate JDK 16 – should return true
            System.setProperty("java.version", "16.0.0");
            assertTrue("Expected true for java.version=16.0.0", EnvUtil.isJDK16OrHigher());

            // Simulate JDK 16.0.1 – should also return true
            System.setProperty("java.version", "16.0.1");
            assertTrue("Expected true for java.version=16.0.1", EnvUtil.isJDK16OrHigher());

            // Simulate JDK 15 – should return false
            System.setProperty("java.version", "15.0.2");
            assertFalse("Expected false for java.version=15.0.2", EnvUtil.isJDK16OrHigher());

            // Simulate a non‑numeric version string – should safely return false
            System.setProperty("java.version", "bogus");
            assertFalse("Expected false for non‑numeric java.version", EnvUtil.isJDK16OrHigher());

        } finally {
            // Restore the original property (or clear it if it was not set)
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
