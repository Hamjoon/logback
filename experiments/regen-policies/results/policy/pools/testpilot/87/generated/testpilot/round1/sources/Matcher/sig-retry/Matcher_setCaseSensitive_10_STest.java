package ch.qos.logback.core.boolex;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setCaseSensitive(boolean)}.
 */
public class Matcher_setCaseSensitive_10_STest {

    /**
     * Verifies that {@code setCaseSensitive} correctly updates the internal
     * {@code caseSensitive} flag. The flag is accessed via reflection because
     * {@code Matcher} does not expose a public getter.
     */
    @Test
    public void testSetCaseSensitive() throws Exception {
        // Create a minimal concrete Matcher implementation.
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(Object event) {
                return false;
            }
        };

        // The field is declared in Matcher (the abstract superclass).
        Field caseSensitiveField = Matcher.class.getDeclaredField("caseSensitive");
        caseSensitiveField.setAccessible(true);

        // Default value (as defined by Matcher) should be true.
        assertTrue("Default caseSensitive should be true",
                (Boolean) caseSensitiveField.get(matcher));

        // Set to false and verify.
        matcher.setCaseSensitive(false);
        assertFalse("caseSensitive should be false after setCaseSensitive(false)",
                (Boolean) caseSensitiveField.get(matcher));

        // Set back to true and verify.
        matcher.setCaseSensitive(true);
        assertTrue("caseSensitive should be true after setCaseSensitive(true)",
                (Boolean) caseSensitiveField.get(matcher));
    }
}
