package ch.qos.logback.core.util;

import ch.qos.logback.core.util.EnvUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link EnvUtil#isJDK6OrHigher()}.
 *
 * The method determines the JDK version by inspecting the {@code java.version}
 * system property. This test temporarily overrides that property with a set of
 * representative version strings and verifies the returned boolean.
 */
public class EnvUtil_isJDK6OrHigher_4_STest {

    @Test
    public void testIsJDK6OrHigher() {
        // Preserve the original property so we can restore it after the test.
        String originalVersion = System.getProperty("java.version");

        try {
            // Versions lower than 1.6 should yield false.
            System.setProperty("java.version", "1.5.0_22");
            assertThat("Java 1.5 should not be considered JDK6 or higher",
                    EnvUtil.isJDK6OrHigher(), Matchers.is(false));

            // Exactly 1.6 should yield true.
            System.setProperty("java.version", "1.6.0_45");
            assertThat("Java 1.6 should be considered JDK6 or higher",
                    EnvUtil.isJDK6OrHigher(), Matchers.is(true));

            // 1.7 and later should also yield true.
            System.setProperty("java.version", "1.7.0_80");
            assertThat("Java 1.7 should be considered JDK6 or higher",
                    EnvUtil.isJDK6OrHigher(), Matchers.is(true));

            // Post‑Java‑8 version strings (e.g., "9", "11.0.2") should be true.
            System.setProperty("java.version", "9");
            assertThat("Java 9 should be considered JDK6 or higher",
                    EnvUtil.isJDK6OrHigher(), Matchers.is(true));

            System.setProperty("java.version", "11.0.2");
            assertThat("Java 11 should be considered JDK6 or higher",
                    EnvUtil.isJDK6OrHigher(), Matchers.is(true));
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
