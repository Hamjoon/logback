package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setCaseSensitive_10_SBTest {

    // Minimal concrete implementation of the abstract Matcher class
    private static class DummyMatcher extends Matcher<Object> {
        @Override
        public boolean matches(Object event) {
            return false; // not relevant for this test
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
