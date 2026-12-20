package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_equals_12_STest {

    @Test
    public void testEquals() {
        // Create two fresh instances – they should be equal because all fields have default values.
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        // Reflexivity
        assertTrue("Object must be equal to itself", tm1.equals(tm1));

        // Symmetry and basic equality with another default‑initialized instance
        assertTrue("Two default instances should be equal", tm1.equals(tm2));
        assertTrue("Equality must be symmetric", tm2.equals(tm1));

        // Comparison with null must return false
        assertFalse("Object must not be equal to null", tm1.equals(null));

        // Comparison with an object of a different type must return false
        assertFalse("Object must not be equal to an instance of another class", tm1.equals("some string"));

        // Change a property on the first instance and verify inequality
        // (TimestampModel defines a 'pattern' property; if the API changes, adjust accordingly.)
        tm1.setPattern("yyyy-MM-dd");
        assertFalse("Instances with different pattern values must not be equal", tm1.equals(tm2));

        // Make the second instance match the first and verify equality again
        tm2.setPattern("yyyy-MM-dd");
        assertTrue("Instances with identical pattern values must be equal", tm1.equals(tm2));
        assertTrue("Equality must remain symmetric after mutation", tm2.equals(tm1));
    }
}
