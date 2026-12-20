package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCaseSensitive_9_STest {

    @Test
    public void testIsCaseSensitive() {
        // Create a minimal concrete Matcher implementation.
        Matcher matcher = new Matcher() {
            @Override
            public void start() {
                // no‑op for this test
            }

            @Override
            public void stop() {
                // no‑op for this test
            }

            @Override
            public boolean isStarted() {
                // always report started – not relevant for this test
                return true;
            }

            @Override
            public boolean matches(String s) {
                // dummy implementation – not used in this test
                return false;
            }
        };

        // By default a Matcher is case‑sensitive (as defined by the Logback implementation).
        assertTrue("Default Matcher should be case‑sensitive", matcher.isCaseSensitive());

        // Enable case‑sensitivity explicitly and verify.
        matcher.setCaseSensitive(true);
        assertTrue("Matcher should report case‑sensitive after being set to true", matcher.isCaseSensitive());

        // Disable case‑sensitivity and verify.
        matcher.setCaseSensitive(false);
        assertFalse("Matcher should report case‑insensitive after being set to false", matcher.isCaseSensitive());
    }
}
