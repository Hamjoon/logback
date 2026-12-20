package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isCaseSensitive_9_STest {

    @Test
    public void testIsCaseSensitive() {
        // Create a concrete Matcher via an anonymous subclass with a generic type
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean matches(Object o) {
                // Simple stub implementation – not relevant for this test
                return false;
            }
        };

        // 1. Verify the default value (should be false)
        assertFalse("Default case sensitivity should be false", matcher.isCaseSensitive());

        // 2. Turn case‑sensitivity on and verify
        matcher.setCaseSensitive(true);
        assertTrue("Case sensitivity should be true after setting to true", matcher.isCaseSensitive());

        // 3. Turn it off again and verify
        matcher.setCaseSensitive(false);
        assertFalse("Case sensitivity should be false after setting to false", matcher.isCaseSensitive());
    }
}
