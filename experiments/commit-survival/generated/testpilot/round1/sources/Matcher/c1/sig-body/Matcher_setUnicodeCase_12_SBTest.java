package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Matcher_setUnicodeCase_12_SBTest {

    @Test
    public void testSetUnicodeCase() throws Exception {
        // Create a minimal concrete Matcher instance
        Matcher matcher = new Matcher() {
            @Override public void start() {}
            @Override public void stop() {}
            @Override public boolean isStarted() { return false; }
            @Override public String getName() { return "testMatcher"; }
            @Override public void setName(String name) {}
        };

        // Access the private 'unicodeCase' field via reflection
        Field unicodeCaseField = Matcher.class.getDeclaredField("unicodeCase");
        unicodeCaseField.setAccessible(true);

        // Default value should be false
        assertFalse("unicodeCase should be false by default",
                (Boolean) unicodeCaseField.get(matcher));

        // Set to true and verify
        matcher.setUnicodeCase(true);
        assertTrue("unicodeCase should be true after setUnicodeCase(true)",
                (Boolean) unicodeCaseField.get(matcher));

        // Set back to false and verify
        matcher.setUnicodeCase(false);
        assertFalse("unicodeCase should be false after setUnicodeCase(false)",
                (Boolean) unicodeCaseField.get(matcher));
    }
}
