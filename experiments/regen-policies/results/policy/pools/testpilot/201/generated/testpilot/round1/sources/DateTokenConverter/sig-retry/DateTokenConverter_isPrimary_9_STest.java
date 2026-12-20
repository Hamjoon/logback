package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link DateTokenConverter#isPrimary()}.
 */
public class DateTokenConverter_isPrimary_9_STest {

    @Test
    public void testIsPrimaryReflectiveToggle() throws Exception {
        // Create a fresh instance.
        DateTokenConverter converter = new DateTokenConverter();

        // Access the private 'primary' field via reflection.
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);

        // Preserve the original value so we can restore it after the test.
        boolean original = primaryField.getBoolean(converter);

        try {
            // Set the flag to true and verify the getter reflects the change.
            primaryField.setBoolean(converter, true);
            assertTrue("When primary flag is set to true, isPrimary() should return true",
                       converter.isPrimary());

            // Set the flag to false and verify again.
            primaryField.setBoolean(converter, false);
            assertFalse("When primary flag is set to false, isPrimary() should return false",
                        converter.isPrimary());
        } finally {
            // Restore the original state to avoid side‑effects for other tests.
            primaryField.setBoolean(converter, original);
        }
    }
}
