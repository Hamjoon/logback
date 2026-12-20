package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DateTokenConverter_isPrimary_9_STest {

    @Test
    public void testIsPrimary() throws Exception {
        // Create an instance using the public no‑arg constructor.
        DateTokenConverter converter = new DateTokenConverter();

        // Access the private 'primary' field via reflection.
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);

        // When the field is true, isPrimary() must return true.
        primaryField.setBoolean(converter, true);
        assertTrue("isPrimary() should return true when the internal 'primary' flag is true",
                converter.isPrimary());

        // When the field is false, isPrimary() must return false.
        primaryField.setBoolean(converter, false);
        assertFalse("isPrimary() should return false when the internal 'primary' flag is false",
                converter.isPrimary());
    }
}
