package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DateTokenConverter_isPrimary_9_STest {

    @Test
    public void testIsPrimary() {
        // Create a fresh instance – by default it should not be primary.
        DateTokenConverter converter = new DateTokenConverter();
        assertFalse("Newly created converter must not be primary", converter.isPrimary());

        // Explicitly mark it as primary using the public setter.
        converter.setPrimary(true);
        assertTrue("Converter should report primary after setPrimary(true)", converter.isPrimary());

        // Reset to non‑primary and verify the change is reflected.
        converter.setPrimary(false);
        assertFalse("Converter should report non‑primary after setPrimary(false)", converter.isPrimary());
    }
}
