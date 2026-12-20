package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link TimestampModel#equals(Object)}.
 *
 * The original test used non‑existent setter methods (setPattern, setTimeZone, setLocale).
 * The {@code TimestampModel} class does not expose public setters, therefore the test
 * now manipulates the underlying fields via reflection. This approach works
 * regardless of the visibility of the fields and keeps the test focused on the
 * behaviour of {@code equals}.
 */
public class TimestampModel_equals_12_STest {

    /**
     * Utility to set a (possibly private) field on an object using reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            throw new AssertionError("Field '" + fieldName + "' not found in " + target.getClass(), e);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Unable to access field '" + fieldName + "' in " + target.getClass(), e);
        }
    }

    @Test
    public void testEquals() {
        // two freshly created instances should be equal (all fields are null)
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        // reflexive
        assertTrue("Object must be equal to itself", tm1.equals(tm1));

        // symmetric & basic equality
        assertTrue("Two default instances should be equal", tm1.equals(tm2));
        assertTrue("Symmetry: second instance should be equal to first", tm2.equals(tm1));

        // comparison with null and different type
        assertFalse("Never equal to null", tm1.equals(null));
        assertFalse("Never equal to an unrelated type", tm1.equals("some string"));

        // change a property on one instance – they must no longer be equal
        setField(tm1, "pattern", "yyyy-MM-dd");
        assertFalse("Instances differ after setting pattern on only one", tm1.equals(tm2));

        // make the second instance match the first – equality should be restored
        setField(tm2, "pattern", "yyyy-MM-dd");
        assertTrue("Instances should be equal after matching pattern", tm1.equals(tm2));

        // change another property – inequality again
        setField(tm1, "timeZone", "UTC");
        assertFalse("Instances differ after setting timeZone on only one", tm1.equals(tm2));

        // match the second instance again
        setField(tm2, "timeZone", "UTC");
        assertTrue("Instances should be equal after matching timeZone", tm1.equals(tm2));

        // finally, change locale – inequality
        setField(tm1, "locale", "en_US");
        assertFalse("Instances differ after setting locale on only one", tm1.equals(tm2));

        // and match it
        setField(tm2, "locale", "en_US");
        assertTrue("Instances should be equal after matching locale", tm1.equals(tm2));
    }
}
