package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#equals(Object)}.
 */
public class TimestampModel_equals_12_SBTest {

    /**
     * Verifies the contract of {@code TimestampModel.equals(Object)}:
     * <ul>
     *   <li>reflexive</li>
     *   <li>symmetrical for equal instances</li>
     *   <li>returns {@code false} for {@code null}</li>
     *   <li>returns {@code false} for objects of a different type</li>
     *   <li>detects differences in each of the three significant fields</li>
     * </ul>
     */
    @Test
    public void testEquals() throws Exception {
        // create two identical instances
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        // set identical values for all fields via reflection (the fields are private in the real class)
        setField(tm1, "datePattern", "yyyy-MM-dd");
        setField(tm2, "datePattern", "yyyy-MM-dd");

        setField(tm1, "scopeStr", "LOCAL");
        setField(tm2, "scopeStr", "LOCAL");

        setField(tm1, "timeReference", "CURRENT");
        setField(tm2, "timeReference", "CURRENT");

        // reflexive
        assertTrue("Object must be equal to itself", tm1.equals(tm1));

        // symmetric and consistent for equal objects
        assertTrue("Identical objects should be equal", tm1.equals(tm2));
        assertTrue("Equality must be symmetric", tm2.equals(tm1));

        // null comparison
        assertFalse("Object must not be equal to null", tm1.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", tm1.equals("some string"));

        // now change each field one by one and verify inequality

        // change datePattern
        setField(tm2, "datePattern", "dd/MM/yyyy");
        assertFalse("Objects with different datePattern must not be equal", tm1.equals(tm2));
        // restore
        setField(tm2, "datePattern", "yyyy-MM-dd");

        // change scopeStr
        setField(tm2, "scopeStr", "GLOBAL");
        assertFalse("Objects with different scopeStr must not be equal", tm1.equals(tm2));
        // restore
        setField(tm2, "scopeStr", "LOCAL");

        // change timeReference
        setField(tm2, "timeReference", "STARTUP");
        assertFalse("Objects with different timeReference must not be equal", tm1.equals(tm2));
        // restore
        setField(tm2, "timeReference", "CURRENT");

        // final check that after restoring all fields they are equal again
        assertTrue("Objects should be equal after restoring original field values", tm1.equals(tm2));
    }

    /**
     * Utility that sets a private field on the given object.
     *
     * @param target the object whose field should be modified
     * @param fieldName the name of the field
     * @param value the value to set
     * @throws Exception if reflection fails
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
