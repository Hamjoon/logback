package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isUnicodeCase_11_SBTest {

    @Test
    public void testIsUnicodeCase() {
        // Create a minimal concrete Matcher instance via an anonymous subclass.
        // Matcher is generic, so we specify Object as the type parameter.
        Matcher<Object> matcher = new Matcher<Object>() {
            @Override
            public boolean evaluate(Object event) {
                // No real evaluation needed for this test.
                return false;
            }
        };

        // By default the unicodeCase flag should be false.
        assertFalse("Default unicodeCase should be false", matcher.isUnicodeCase());

        // Set the flag to true and verify the getter reflects the change.
        matcher.setUnicodeCase(true);
        assertTrue("unicodeCase should be true after setting to true", matcher.isUnicodeCase());

        // Reset the flag to false and verify again.
        matcher.setUnicodeCase(false);
        assertFalse("unicodeCase should be false after setting to false", matcher.isUnicodeCase());
    }
}
