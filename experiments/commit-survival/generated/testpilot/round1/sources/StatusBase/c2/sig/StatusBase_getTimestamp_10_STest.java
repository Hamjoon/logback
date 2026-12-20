// Use this package and copy the imports your test needs.
package ch.qos.logback.core.status;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getTimestamp_10_STest {

    @Test
    public void testGetTimestamp() {
        // Capture the time just before the object is created
        long before = System.currentTimeMillis();

        // Create a StatusBase instance using the default constructor
        StatusBase status = new StatusBase();

        // Capture the time immediately after creation
        long after = System.currentTimeMillis();

        // Retrieve the timestamp from the instance
        long timestamp = status.getTimestamp();

        // The timestamp should be set during construction and therefore lie between
        // the two captured times (allowing for the tiny execution window).
        assertTrue("Timestamp should be set at construction time and be within the expected range",
                timestamp >= before && timestamp <= after);
    }
}
