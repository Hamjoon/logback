package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class Matcher_setUnicodeCase_12_STest {

    @Test
    public void testSetUnicodeCase() throws Exception {
        // Create a Matcher instance (Matcher has a public no‑arg constructor)
        Matcher matcher = new Matcher();

        // Access the private 'unicodeCase' field via reflection
        Field unicodeCaseField = Matcher.class.getDeclaredField("unicodeCase");
        unicodeCaseField.setAccessible(true);

        // The default value must be false
        assertFalse("unicodeCase should be false by default",
                (Boolean) unicodeCaseField.get(matcher));

        // Set the flag to true and verify the internal state changes
        matcher.setUnicodeCase(true);
        assertTrue("unicodeCase should be true after setUnicodeCase(true)",
                (Boolean) unicodeCaseField.get(matcher));

        // Reset the flag to false and verify again
        matcher.setUnicodeCase(false);
        assertFalse("unicodeCase should be false after setUnicodeCase(false)",
                (Boolean) unicodeCaseField.get(matcher));
    }
}
