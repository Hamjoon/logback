package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Verifies the behaviour of {@link DateTokenConverter#isPrimary()}.
 *
 * The original test tried to call a non‑existent {@code setPrimary(boolean)} method.
 * The {@code primary} flag is a private field, so we manipulate it via reflection.
 */
public class DateTokenConverter_isPrimary_9_STest {

    @Test
    public void testIsPrimary() throws Exception {
        // Create a new instance – by default it should not be primary.
        DateTokenConverter converter = new DateTokenConverter();
        assertFalse("Default isPrimary() should be false", converter.isPrimary());

        // Obtain the private 'primary' field via reflection.
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);

        // Switch to primary and verify the change is reflected.
        primaryField.set(converter, true);
        assertTrue("isPrimary() should return true after setting primary to true",
                converter.isPrimary());

        // Switch back to non‑primary and verify again.
        primaryField.set(converter, false);
        assertFalse("isPrimary() should return false after setting primary to false",
                converter.isPrimary());
    }
}
