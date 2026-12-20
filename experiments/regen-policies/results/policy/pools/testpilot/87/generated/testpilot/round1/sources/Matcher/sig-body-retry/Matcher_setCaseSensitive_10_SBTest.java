package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setCaseSensitive_10_SBTest {

    /**
     * A minimal concrete Matcher that compares a fixed pattern against the supplied
     * string, honouring the {@code caseSensitive} flag defined in the base class.
     */
    private static class SimpleMatcher extends Matcher implements LifeCycle {
        private final String pattern;

        SimpleMatcher(String pattern) {
            this.pattern = pattern;
        }

        @Override
        public boolean matches(String s) {
            // Use the public accessor provided by Matcher instead of accessing the
            // private field directly.
            if (isCaseSensitive()) {
                return pattern.equals(s);
            } else {
                return pattern.equalsIgnoreCase(s);
            }
        }

        // LifeCycle contract – no‑op for this simple test implementation
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
    }

    @Test
    public void testSetCaseSensitive() {
        // default is case‑sensitive
        SimpleMatcher matcher = new SimpleMatcher("AbC");
        assertTrue("Exact match should succeed when caseSensitive is true", matcher.matches("AbC"));
        assertFalse("Different case should fail when caseSensitive is true", matcher.matches("abc"));

        // switch to case‑insensitive mode
        matcher.setCaseSensitive(false);
        assertTrue("Match should succeed irrespective of case when caseSensitive is false (lowercase)",
                matcher.matches("abc"));
        assertTrue("Match should succeed irrespective of case when caseSensitive is false (uppercase)",
                matcher.matches("ABC"));
        assertTrue("Match should succeed irrespective of case when caseSensitive is false (mixed)",
                matcher.matches("aBc"));

        // revert back to case‑sensitive mode
        matcher.setCaseSensitive(true);
        assertTrue("Exact match should succeed after resetting to caseSensitive true", matcher.matches("AbC"));
        assertFalse("Mismatched case should fail after resetting to caseSensitive true", matcher.matches("abc"));
    }
}
