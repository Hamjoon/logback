package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCaseSensitive_9_SBTest {

    // Simple concrete Matcher implementation for testing purposes.
    // The Matcher class in this version is not generic, so we extend it as a raw type.
    private static class TestMatcher extends Matcher {
        @Override
        public boolean matches(Object event) {
            // No real matching logic needed for this test.
            return false;
        }
    }

    @Test
    public void testIsCaseSensitive() {
        // Instantiate the concrete matcher
        TestMatcher matcher = new TestMatcher();

        // By default, Matcher should be case‑sensitive (true)
        assertTrue("Default caseSensitive should be true", matcher.isCaseSensitive());

        // Change the flag to false and verify the getter reflects the change
        matcher.setCaseSensitive(false);
        assertFalse("After setting to false, caseSensitive should be false", matcher.isCaseSensitive());

        // Change back to true and verify again
        matcher.setCaseSensitive(true);
        assertTrue("After setting back to true, caseSensitive should be true", matcher.isCaseSensitive());
    }
}
