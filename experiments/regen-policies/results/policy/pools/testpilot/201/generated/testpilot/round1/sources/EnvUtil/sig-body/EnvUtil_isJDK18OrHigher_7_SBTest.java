package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnvUtil#isJDK18OrHigher()}.
 * The test temporarily changes the {@code java.version} system property
 * to simulate different JDK versions and verifies the method's result.
 */
public class EnvUtil_isJDK18OrHigher_7_SBTest {

    @Test
    public void testIsJDK18OrHigher() {
        // Preserve the original java.version value so we can restore it later.
        String originalVersion = System.getProperty("java.version");
        try {
            // Simulate a JDK 1.7 environment – should return false.
            System.setProperty("java.version", "1.7.0_80");
            assertThat("JDK 1.7 should not be considered 1.8 or higher",
                    EnvUtil.isJDK18OrHigher(), is(false));

            // Simulate a JDK 1.8 environment – should return true.
            System.setProperty("java.version", "1.8.0_231");
            assertThat("JDK 1.8 should be considered 1.8 or higher",
                    EnvUtil.isJDK18OrHigher(), is(true));

            // Simulate a JDK 9 (or later) environment – should also return true.
            System.setProperty("java.version", "9.0.4");
            assertThat("JDK 9 should be considered 1.8 or higher",
                    EnvUtil.isJDK18OrHigher(), is(true));

        } finally {
            // Restore the original java.version property to avoid side‑effects on other tests.
            if (originalVersion != null) {
                System.setProperty("java.version", originalVersion);
            } else {
                System.clearProperty("java.version");
            }
        }
    }
}
