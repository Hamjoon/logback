package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCaseSensitive_9_STest {

    @Test
    public void testIsCaseSensitive() {
        // Create a minimal concrete Matcher implementation
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // dummy implementation – not relevant for this test
                return false;
            }
        };

        // By default a Matcher should be case‑sensitive
        assertTrue("Default case sensitivity should be true", matcher.isCaseSensitive());

        // Change the flag to false and verify
        matcher.setCaseSensitive(false);
        assertFalse("Case sensitivity should be false after setting to false", matcher.isCaseSensitive());

        // Change it back to true and verify again
        matcher.setCaseSensitive(true);
        assertTrue("Case sensitivity should be true after setting to true", matcher.isCaseSensitive());
    }
}
