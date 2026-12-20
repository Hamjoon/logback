package ch.qos.logback.core.boolex;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_setCaseSensitive_10_SBTest {

    @Test
    public void testSetCaseSensitive() {
        // Use a concrete Matcher implementation that provides setPattern
        Matcher matcher = new RegexMatcher();

        // Provide a simple pattern
        matcher.setPattern("abc");
        // Attach a context (required for start/stop lifecycle in Logback)
        matcher.setContext(new ContextBase());

        // 1. Case‑sensitive matching (default)
        matcher.setCaseSensitive(true);
        matcher.start();
        assertFalse("Matcher should be case‑sensitive and not match \"ABC\" when pattern is \"abc\"",
                matcher.matches("ABC"));
        matcher.stop();

        // 2. Switch to case‑insensitive matching
        matcher.setCaseSensitive(false);
        matcher.start();
        assertTrue("Matcher should be case‑insensitive and match \"ABC\" when pattern is \"abc\"",
                matcher.matches("ABC"));
        matcher.stop();
    }
}
