package ch.qos.logback.core.model;

import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class TimestampModel_hashCode_11_STest {

    /**
     * Utility that sets a (possibly private) field on the given object.
     */
    private static void setField(Object target, String fieldName, String value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Unable to set field '" + fieldName + "' on " + target, e);
        }
    }

    @Test
    public void testHashCode() {
        // create two instances with identical state
        TimestampModel tm1 = new TimestampModel();
        setField(tm1, "pattern", "yyyy-MM-dd");
        setField(tm1, "timeZone", "UTC");

        TimestampModel tm2 = new TimestampModel();
        setField(tm2, "pattern", "yyyy-MM-dd");
        setField(tm2, "timeZone", "UTC");

        // hashCode must be consistent across multiple invocations
        int hc1First = tm1.hashCode();
        int hc1Second = tm1.hashCode();
        assertEquals("hashCode should be consistent", hc1First, hc1Second);

        // equal objects must have the same hashCode
        assertEquals("Objects with same state must have equal hashCodes",
                tm1.hashCode(), tm2.hashCode());

        // create a third instance with a different pattern
        TimestampModel tm3 = new TimestampModel();
        setField(tm3, "pattern", "yyyy/MM/dd");
        setField(tm3, "timeZone", "UTC");

        // different state should (very likely) produce a different hashCode
        assertNotEquals("Different state should yield different hashCodes",
                tm1.hashCode(), tm3.hashCode());

        // change only the time zone and verify hashCode changes
        TimestampModel tm4 = new TimestampModel();
        setField(tm4, "pattern", "yyyy-MM-dd");
        setField(tm4, "timeZone", "PST");

        assertNotEquals("Changing time zone should affect hashCode",
                tm1.hashCode(), tm4.hashCode());
    }
}
