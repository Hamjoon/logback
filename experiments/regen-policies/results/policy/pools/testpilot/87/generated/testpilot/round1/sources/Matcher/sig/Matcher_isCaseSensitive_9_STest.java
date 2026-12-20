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
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }

            @Override
            public boolean isStarted() {
                // always report started for simplicity
                return true;
            }
        };

        // By default the case‑sensitivity flag should be false (the default in Matcher).
        assertFalse("Default case‑sensitivity should be false", matcher.isCaseSensitive());

        // Set to true and verify.
        matcher.setCaseSensitive(true);
        assertTrue("Matcher should report case‑sensitive after being set to true", matcher.isCaseSensitive());

        // Set back to false and verify.
        matcher.setCaseSensitive(false);
        assertFalse("Matcher should report not case‑sensitive after being set to false", matcher.isCaseSensitive());
    }
}
