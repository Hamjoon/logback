package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setCaseSensitive_10_SBTest {

    // Minimal concrete implementation of the (non‑generic) abstract Matcher class
    private static class DummyMatcher extends Matcher {
        @Override
        public boolean matches(Object event) {
            // The actual matching logic is irrelevant for this test
            return false;
        }
    }

    @Test
    public void testSetCaseSensitive() {
        DummyMatcher matcher = new DummyMatcher();

        // By default the matcher should be case‑sensitive (true)
        assertTrue("Default caseSensitive should be true", matcher.isCaseSensitive());

        // Switch to case‑insensitive mode
        matcher.setCaseSensitive(false);
        assertFalse("After setCaseSensitive(false) it should be false", matcher.isCaseSensitive());

        // Switch back to case‑sensitive mode
        matcher.setCaseSensitive(true);
        assertTrue("After setCaseSensitive(true) it should be true again", matcher.isCaseSensitive());
    }
}
