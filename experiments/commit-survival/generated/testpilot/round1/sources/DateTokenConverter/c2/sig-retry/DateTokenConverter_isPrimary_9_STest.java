package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link DateTokenConverter#isPrimary()} method.
 * <p>
 * The {@code DateTokenConverter} does not expose a public {@code setPrimary(boolean)}
 * method.  The test therefore uses reflection to manipulate the internal {@code primary}
 * flag and verifies that {@code isPrimary()} reflects the changes correctly.
 * </p>
 */
public class DateTokenConverter_isPrimary_9_STest {

    /**
     * Sets the private {@code primary} field of a {@link DateTokenConverter}
     * instance via reflection.
     *
     * @param converter the instance whose flag should be changed
     * @param value the new value for the {@code primary} flag
     * @throws Exception if the reflective access fails
     */
    private void setPrimary(DateTokenConverter converter, boolean value) throws Exception {
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);
        primaryField.setBoolean(converter, value);
    }

    @Test
    public void testIsPrimary() throws Exception {
        // Create a fresh instance – by default it should not be primary.
        DateTokenConverter converter = new DateTokenConverter();
        assertFalse("Newly created converter must not be primary", converter.isPrimary());

        // Explicitly mark it as primary using reflection.
        setPrimary(converter, true);
        assertTrue("Converter should report primary after setting primary to true", converter.isPrimary());

        // Reset to non‑primary and verify the change is reflected.
        setPrimary(converter, false);
        assertFalse("Converter should report non‑primary after setting primary to false", converter.isPrimary());
    }
}
