package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#hashCode()}.
 */
public class TimestampModel_hashCode_11_STest {

    /**
     * Utility method that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, String value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    @Test
    public void testHashCode() throws Exception {
        // Create two instances with identical state
        TimestampModel tm1 = new TimestampModel();
        setField(tm1, "pattern", "yyyy-MM-dd HH:mm:ss");
        setField(tm1, "timeZone", "UTC");
        setField(tm1, "locale", "en");

        TimestampModel tm2 = new TimestampModel();
        setField(tm2, "pattern", "yyyy-MM-dd HH:mm:ss");
        setField(tm2, "timeZone", "UTC");
        setField(tm2, "locale", "en");

        // hashCode must be deterministic
        int hash1First = tm1.hashCode();
        int hash1Second = tm1.hashCode();
        assertEquals("hashCode should be deterministic for the same instance", hash1First, hash1Second);

        // Equal objects (as defined by the model's equals implementation) must have the same hashCode
        assertEquals("Objects with identical state must have identical hashCodes", tm1.hashCode(), tm2.hashCode());

        // Change a field in the second instance – the hashCode should now differ (high probability)
        setField(tm2, "pattern", "dd/MM/yyyy");
        int hashAfterChange = tm2.hashCode();
        assertThat("Changing a significant field should affect hashCode", hashAfterChange, Matchers.not(hash1First));
    }
}
