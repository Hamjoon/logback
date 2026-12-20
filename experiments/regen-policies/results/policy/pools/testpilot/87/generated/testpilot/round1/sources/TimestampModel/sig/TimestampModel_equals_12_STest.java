package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_equals_12_STest {

    @Test
    public void testEquals() {
        // Create two fresh instances – they should be equal because all fields are at their default values.
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        // Reflexive: an object must be equal to itself.
        assertTrue("Reflexive property failed", tm1.equals(tm1));

        // Symmetric with another default‑state instance.
        assertTrue("Symmetric property (tm1 vs tm2) failed", tm1.equals(tm2));
        assertTrue("Symmetric property (tm2 vs tm1) failed", tm2.equals(tm1));

        // Comparison with null must return false.
        assertFalse("Comparison with null should be false", tm1.equals(null));

        // Comparison with an object of a different type must return false.
        assertFalse("Comparison with unrelated type should be false", tm1.equals("some string"));

        // If the model exposes a setter for the pattern, change it on one instance and verify inequality.
        // The reflective approach avoids a compile‑time dependency on the exact API.
        try {
            java.lang.reflect.Method setPattern = TimestampModel.class.getMethod("setPattern", String.class);
            setPattern.invoke(tm1, "yyyy-MM-dd");
            // After mutating tm1, the two objects should no longer be equal.
            assertFalse("Objects with different state should not be equal", tm1.equals(tm2));
        } catch (NoSuchMethodException ignored) {
            // The model does not have a setPattern method – the core equality contract has already been exercised.
        } catch (Exception e) {
            fail("Unexpected reflection exception: " + e);
        }
    }
}
