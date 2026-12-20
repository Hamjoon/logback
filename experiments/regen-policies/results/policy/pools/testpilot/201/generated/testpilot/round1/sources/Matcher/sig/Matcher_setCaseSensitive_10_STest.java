package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class Matcher_setCaseSensitive_10_STest {

    @Test
    public void testSetCaseSensitive() throws Exception {
        // Create a Matcher instance (Matcher is concrete in Logback)
        Matcher matcher = new Matcher();

        // Access the private 'caseSensitive' field via reflection
        Field caseSensitiveField = Matcher.class.getDeclaredField("caseSensitive");
        caseSensitiveField.setAccessible(true);

        // Verify default value (Logback defaults to true)
        assertTrue((Boolean) caseSensitiveField.get(matcher));

        // Set to false and verify
        matcher.setCaseSensitive(false);
        assertFalse((Boolean) caseSensitiveField.get(matcher));

        // Set back to true and verify
        matcher.setCaseSensitive(true);
        assertTrue((Boolean) caseSensitiveField.get(matcher));
    }
}
