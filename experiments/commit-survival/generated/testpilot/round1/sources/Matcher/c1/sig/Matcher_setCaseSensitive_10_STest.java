package ch.qos.logback.core.boolex;

import ch.qos.logback.core.boolex.Matcher;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Matcher#setCaseSensitive(boolean)}.
 */
public class Matcher_setCaseSensitive_10_STest {

    @Test
    public void testSetCaseSensitive() throws Exception {
        // Create a minimal concrete Matcher instance (Matcher is abstract)
        Matcher matcher = new Matcher() {
            @Override
            public boolean matches(String s) {
                // Simple stub – not used in this test
                return false;
            }
        };

        // Verify the default value (Logback's Matcher defaults to true)
        Field caseSensitiveField = Matcher.class.getDeclaredField("caseSensitive");
        caseSensitiveField.setAccessible(true);
        assertTrue("Default caseSensitive should be true", (Boolean) caseSensitiveField.get(matcher));

        // Change the flag to false and verify the internal state
        matcher.setCaseSensitive(false);
        assertFalse("caseSensitive should be false after setCaseSensitive(false)", (Boolean) caseSensitiveField.get(matcher));

        // Change it back to true and verify again
        matcher.setCaseSensitive(true);
        assertTrue("caseSensitive should be true after setCaseSensitive(true)", (Boolean) caseSensitiveField.get(matcher));
    }
}
