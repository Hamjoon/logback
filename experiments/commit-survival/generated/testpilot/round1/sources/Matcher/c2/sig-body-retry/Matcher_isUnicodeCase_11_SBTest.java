package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;

public class Matcher_isUnicodeCase_11_SBTest {

    @Test
    public void testIsUnicodeCase() {
        // Create a minimal concrete Matcher (Matcher is abstract because it requires evaluate()).
        Matcher matcher = new Matcher() {
            // No @Override needed – the method signature matches the abstract definition in Matcher.
            public boolean evaluate(Object event) {
                // Dummy implementation – not relevant for this test.
                return false;
            }
        };

        // By default the unicodeCase flag should be false.
        assertFalse("unicodeCase should be false by default", matcher.isUnicodeCase());

        // Enable Unicode case handling and verify the getter reflects the change.
        matcher.setUnicodeCase(true);
        assertTrue("unicodeCase should be true after setting it to true", matcher.isUnicodeCase());

        // Disable Unicode case handling again and verify.
        matcher.setUnicodeCase(false);
        assertFalse("unicodeCase should be false after setting it back to false", matcher.isUnicodeCase());
    }
}
