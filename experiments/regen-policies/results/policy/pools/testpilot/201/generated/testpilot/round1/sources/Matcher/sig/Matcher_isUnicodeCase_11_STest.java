package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isUnicodeCase_11_STest {

    @Test
    public void testIsUnicodeCase() {
        // Create a minimal concrete instance of the abstract Matcher class
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // No real matching logic needed for this test
                return false;
            }
        };

        // By default the unicodeCase flag should be false
        assertFalse("Unicode case should be false by default", matcher.isUnicodeCase());

        // Enable unicode case and verify the getter reflects the change
        matcher.setUnicodeCase(true);
        assertTrue("Unicode case should be true after setting to true", matcher.isUnicodeCase());

        // Disable unicode case again and verify
        matcher.setUnicodeCase(false);
        assertFalse("Unicode case should be false after setting back to false", matcher.isUnicodeCase());
    }
}
