package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class DateTokenConverter_isPrimary_9_SBTest {

    @Test
    public void testIsPrimary() throws Exception {
        // Create an instance using the default constructor
        DateTokenConverter converter = new DateTokenConverter();

        // Access the private 'primary' field via reflection
        Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
        primaryField.setAccessible(true);

        // Set the field to true and verify isPrimary() returns true
        primaryField.setBoolean(converter, true);
        assertTrue("isPrimary() should return true when primary field is true", converter.isPrimary());

        // Set the field to false and verify isPrimary() returns false
        primaryField.setBoolean(converter, false);
        assertFalse("isPrimary() should return false when primary field is false", converter.isPrimary());
    }
}
