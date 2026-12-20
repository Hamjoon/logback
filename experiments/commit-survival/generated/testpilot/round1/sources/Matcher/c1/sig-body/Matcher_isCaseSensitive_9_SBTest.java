package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCaseSensitive_9_SBTest {

    @Test
    public void testIsCaseSensitive() {
        // Create a minimal concrete Matcher implementation for testing.
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // No real matching logic needed for this test.
                return false;
            }

            @Override
            public void start() {
                // No lifecycle behavior needed.
            }

            @Override
            public void stop() {
                // No lifecycle behavior needed.
            }

            @Override
            public boolean isStarted() {
                // Not relevant for this test.
                return false;
            }
        };

        // By default a Matcher should be case‑sensitive.
        assertTrue("Matcher should be case‑sensitive by default", matcher.isCaseSensitive());

        // Changing the flag should be reflected by the accessor.
        matcher.setCaseSensitive(false);
        assertFalse("Matcher should report case‑insensitive after setter call", matcher.isCaseSensitive());

        // Re‑enable case sensitivity and verify again.
        matcher.setCaseSensitive(true);
        assertTrue("Matcher should report case‑sensitive after resetting the flag", matcher.isCaseSensitive());
    }
}
