package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DateTokenConverter#isPrimary()}.
 * The test verifies that the method returns the actual value of the
 * internal {@code primary} flag, regardless of how that flag is set.
 */
public class DateTokenConverter_isPrimary_9_SBTest {

    @Test
    public void testIsPrimary() throws Exception {
        // Create a fresh instance using the default constructor.
        DateTokenConverter converter = new DateTokenConverter();

        // Access the private 'primary' field via reflection.
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);

        // Scenario 1: primary = true
        primaryField.setBoolean(converter, true);
        assertTrue("isPrimary() should return true when the internal flag is true",
                converter.isPrimary());

        // Scenario 2: primary = false
        primaryField.setBoolean(converter, false);
        assertFalse("isPrimary() should return false when the internal flag is false",
                converter.isPrimary());
    }
}
