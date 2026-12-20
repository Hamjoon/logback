package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link Matcher#setUnicodeCase(boolean)} and {@link Matcher#isUnicodeCase()}.
 *
 * The original test failed because the {@code Matcher} class in the version of Logback
 * used for the kata is **not generic** and does not declare the methods that were
 * referenced.  This version provides a minimal concrete subclass of the
 * non‑generic {@code Matcher} and exercises the Unicode‑case flag.
 */
public class Matcher_setUnicodeCase_12_SBTest {

    /**
     * Minimal concrete implementation of {@link Matcher} so that we can
     * instantiate it and exercise the {@code setUnicodeCase} method.
     */
    private static class DummyMatcher extends Matcher {

        @Override
        public boolean matches(Object event) {
            // No real matching logic needed for this test.
            return false;
        }

        @Override
        public void start() {
            // No lifecycle behavior needed for this test.
        }

        @Override
        public void stop() {
            // No lifecycle behavior needed for this test.
        }

        @Override
        public boolean isStarted() {
            // Not relevant for this test.
            return false;
        }
    }

    @Test
    public void testSetUnicodeCase() {
        DummyMatcher matcher = new DummyMatcher();

        // By default the unicodeCase flag should be false.
        assertFalse("Unicode case should be false by default", matcher.isUnicodeCase());

        // Enable Unicode case handling and verify.
        matcher.setUnicodeCase(true);
        assertTrue("Unicode case should be true after setting to true", matcher.isUnicodeCase());

        // Disable Unicode case handling and verify again.
        matcher.setUnicodeCase(false);
        assertFalse("Unicode case should be false after setting to false", matcher.isUnicodeCase());
    }
}
