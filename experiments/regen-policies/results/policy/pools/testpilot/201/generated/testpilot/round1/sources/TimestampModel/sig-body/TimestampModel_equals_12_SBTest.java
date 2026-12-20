package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_equals_12_SBTest {

    @Test
    public void testEquals() throws Exception {
        // create two fresh instances
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        // set identical field values via reflection
        setField(tm1, "datePattern", "yyyy-MM-dd");
        setField(tm1, "scopeStr", "myScope");
        setField(tm1, "timeReference", "myRef");

        setField(tm2, "datePattern", "yyyy-MM-dd");
        setField(tm2, "scopeStr", "myScope");
        setField(tm2, "timeReference", "myRef");

        // reflexive, symmetric and null checks
        assertTrue("Same instance should be equal", tm1.equals(tm1));
        assertTrue("Identical objects should be equal", tm1.equals(tm2));
        assertTrue("Equality should be symmetric", tm2.equals(tm1));
        assertFalse("Object should not be equal to null", tm1.equals(null));
        assertFalse("Object should not be equal to different class", tm1.equals(new Object()));

        // change one field and verify inequality
        setField(tm2, "datePattern", "dd/MM/yyyy");
        assertFalse("Objects with different datePattern must not be equal", tm1.equals(tm2));

        // restore datePattern and change another field
        setField(tm2, "datePattern", "yyyy-MM-dd");
        setField(tm2, "scopeStr", "otherScope");
        assertFalse("Objects with different scopeStr must not be equal", tm1.equals(tm2));

        // restore scopeStr and change the last field
        setField(tm2, "scopeStr", "myScope");
        setField(tm2, "timeReference", "otherRef");
        assertFalse("Objects with different timeReference must not be equal", tm1.equals(tm2));
    }

    /**
     * Helper that sets a (possibly private) field on the given object.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
