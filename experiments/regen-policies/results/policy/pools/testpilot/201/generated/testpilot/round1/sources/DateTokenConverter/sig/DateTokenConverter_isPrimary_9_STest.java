package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link DateTokenConverter#isPrimary()}.
 */
public class DateTokenConverter_isPrimary_9_STest {

    @Test
    public void testIsPrimary() throws Exception {
        // Create a fresh instance – the default value of the private 'primary' field should be false.
        DateTokenConverter converter = new DateTokenConverter();
        assertFalse("Default primary flag should be false", converter.isPrimary());

        // Obtain the private 'primary' field via reflection.
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);

        // Set the flag to true and verify the getter reflects the change.
        primaryField.setBoolean(converter, true);
        assertTrue("When primary flag is set to true, isPrimary() should return true", converter.isPrimary());

        // Reset the flag to false and verify again.
        primaryField.setBoolean(converter, false);
        assertFalse("When primary flag is set back to false, isPrimary() should return false", converter.isPrimary());
    }
}
