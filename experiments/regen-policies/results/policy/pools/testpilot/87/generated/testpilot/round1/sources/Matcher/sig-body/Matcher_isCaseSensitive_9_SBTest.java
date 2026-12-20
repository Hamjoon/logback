package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCaseSensitive_9_SBTest {

    @Test
    public void testIsCaseSensitive() {
        // Create a minimal concrete Matcher instance via an anonymous subclass
        Matcher<String> matcher = new Matcher<String>() {
            @Override
            public boolean matches(String s) {
                return false; // implementation not relevant for this test
            }
        };

        // By default a Matcher is case‑sensitive
        assertTrue("Default should be case‑sensitive", matcher.isCaseSensitive());

        // Change to case‑insensitive and verify
        matcher.setCaseSensitive(false);
        assertFalse("After setting to false, should be case‑insensitive", matcher.isCaseSensitive());

        // Change back to case‑sensitive and verify again
        matcher.setCaseSensitive(true);
        assertTrue("After setting back to true, should be case‑sensitive", matcher.isCaseSensitive());
    }
}
