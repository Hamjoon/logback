package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_equals_12_STest {

    @Test
    public void testEquals() {
        // create two identical TimestampModel instances
        TimestampModel tm1 = new TimestampModel();
        tm1.pattern = "yyyy-MM-dd";
        tm1.timeZone = "UTC";
        tm1.relative = false;

        TimestampModel tm2 = new TimestampModel();
        tm2.pattern = "yyyy-MM-dd";
        tm2.timeZone = "UTC";
        tm2.relative = false;

        // reflexive
        assertTrue("Object must be equal to itself", tm1.equals(tm1));

        // symmetric & logical equality
        assertTrue("Objects with same state must be equal", tm1.equals(tm2));
        assertTrue("Symmetry of equals", tm2.equals(tm1));

        // null comparison
        assertFalse("Object must not be equal to null", tm1.equals(null));

        // different type comparison
        assertFalse("Object must not be equal to an instance of another class", tm1.equals("some string"));

        // change a field and verify inequality
        tm2.pattern = "dd/MM/yyyy";
        assertFalse("Objects with different state must not be equal", tm1.equals(tm2));
    }
}
