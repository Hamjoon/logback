package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isUnicodeCase_11_STest {

    @Test
    public void testIsUnicodeCase() {
        // Create a minimal concrete Matcher instance using an anonymous subclass.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // Simple stub implementation – always returns false.
                return false;
            }
        };

        // By default the unicodeCase flag should be false.
        assertFalse("Unicode case should be false by default", matcher.isUnicodeCase());

        // Enable Unicode case handling.
        matcher.setUnicodeCase(true);
        assertTrue("Unicode case should be true after setting it", matcher.isUnicodeCase());

        // Disable it again to ensure the setter works both ways.
        matcher.setUnicodeCase(false);
        assertFalse("Unicode case should be false after resetting it", matcher.isUnicodeCase());
    }
}
