package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Matcher#setCaseSensitive(boolean)}.
 */
public class Matcher_setCaseSensitive_10_SBTest {

    @Test
    public void testSetCaseSensitive() {
        // Create a real‑method mock of the abstract Matcher class.
        Matcher matcher = Mockito.mock(Matcher.class, Mockito.CALLS_REAL_METHODS);

        // By default the matcher should be case‑sensitive.
        assertTrue("Default caseSensitive should be true", matcher.isCaseSensitive());

        // Switch to case‑insensitive and verify.
        matcher.setCaseSensitive(false);
        assertFalse("After setCaseSensitive(false) it should be false", matcher.isCaseSensitive());

        // Switch back to case‑sensitive and verify again.
        matcher.setCaseSensitive(true);
        assertTrue("After setCaseSensitive(true) it should be true", matcher.isCaseSensitive());
    }
}
