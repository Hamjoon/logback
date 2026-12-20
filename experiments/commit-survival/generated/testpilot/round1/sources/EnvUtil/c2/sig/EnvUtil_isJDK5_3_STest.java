package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class EnvUtil_isJDK5_3_STest {

    @Test
    public void testIsJDK5() {
        // Preserve the original java.version property to avoid side‑effects.
        String originalVersion = System.getProperty("java.version");
        try {
            // Simulate a JDK 5 environment.
            System.setProperty("java.version", "1.5.0_22");
            assertTrue("Expected isJDK5() to return true for version 1.5.x", EnvUtil.isJDK5());

            // Simulate a JDK 6 environment.
            System.setProperty("java.version", "1.6.0_45");
            assertFalse("Expected isJDK5() to return false for version 1.6.x", EnvUtil.isJDK5());

            // Simulate a modern Java version (e.g., Java 11).
            System.setProperty("java.version", "11.0.2");
            assertFalse("Expected isJDK5() to return false for version 11.x", EnvUtil.isJDK5());
        } finally {
            // Restore the original property value.
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
