package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.DateTokenConverter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class DateTokenConverter_isPrimary_9_SBTest {

    @Test
    public void testIsPrimary() {
        DateTokenConverter converter = new DateTokenConverter();

        // set the private 'primary' field to true via reflection
        try {
            Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
            primaryField.setAccessible(true);
            primaryField.setBoolean(converter, true);
        } catch (Exception e) {
            fail("Unable to set primary field to true: " + e);
        }
        assertTrue("isPrimary() should return true when primary flag is true", converter.isPrimary());

        // set the private 'primary' field to false via reflection
        try {
            Field primaryField = DateTokenConverter.class.getDeclaredField("primary");
            primaryField.setAccessible(true);
            primaryField.setBoolean(converter, false);
        } catch (Exception e) {
            fail("Unable to set primary field to false: " + e);
        }
        assertFalse("isPrimary() should return false when primary flag is false", converter.isPrimary());
    }
}
