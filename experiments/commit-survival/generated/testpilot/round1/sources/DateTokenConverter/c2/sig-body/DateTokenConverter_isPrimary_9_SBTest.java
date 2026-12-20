package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link DateTokenConverter#isPrimary()}.
 */
public class DateTokenConverter_isPrimary_9_SBTest {

    @Test
    public void testIsPrimary() throws Exception {
        // Create a fresh instance – the default value of the 'primary' flag should be false.
        DateTokenConverter converter = new DateTokenConverter();
        assertFalse("primary should be false by default", converter.isPrimary());

        // Use reflection to flip the private 'primary' field to true.
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);
        primaryField.setBoolean(converter, true);
        assertTrue("primary should be true after setting the field", converter.isPrimary());

        // Reset the flag back to false and verify again.
        primaryField.setBoolean(converter, false);
        assertFalse("primary should be false after resetting the field", converter.isPrimary());
    }
}
