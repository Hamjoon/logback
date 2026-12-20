package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_equals_12_STest {

    @Test
    public void testEquals() {
        // create two identical TimestampModel instances
        TimestampModel tm1 = new TimestampModel();
        tm1.setPattern("yyyy-MM-dd");
        tm1.setTimeZone("UTC");
        tm1.setRelative(false);

        TimestampModel tm2 = new TimestampModel();
        tm2.setPattern("yyyy-MM-dd");
        tm2.setTimeZone("UTC");
        tm2.setRelative(false);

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
        tm2.setPattern("dd/MM/yyyy");
        assertFalse("Objects with different state must not be equal", tm1.equals(tm2));
    }
}
