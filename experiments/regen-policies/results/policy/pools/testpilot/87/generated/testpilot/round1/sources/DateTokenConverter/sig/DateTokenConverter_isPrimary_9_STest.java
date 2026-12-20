package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

public class DateTokenConverter_isPrimary_9_STest {

    @Test
    public void testIsPrimary() {
        // Create a new instance – by default it should not be primary.
        DateTokenConverter converter = new DateTokenConverter();
        assertFalse("Default isPrimary() should be false", converter.isPrimary());

        // Switch to primary and verify the change is reflected.
        converter.setPrimary(true);
        assertTrue("isPrimary() should return true after setPrimary(true)", converter.isPrimary());

        // Switch back to non‑primary and verify again.
        converter.setPrimary(false);
        assertFalse("isPrimary() should return false after setPrimary(false)", converter.isPrimary());
    }
}
