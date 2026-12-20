package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getTimestamp_10_SBTest {

    @Test
    public void testGetTimestamp() {
        // Capture the time just before creating the StatusBase instance
        long before = System.currentTimeMillis();

        // Create a concrete StatusBase instance (the class is concrete, not abstract)
        StatusBase status = new StatusBase(Status.INFO, this, "test message");

        // Capture the time just after creation
        long after = System.currentTimeMillis();

        // Retrieve the timestamp from the instance
        long timestamp = status.getTimestamp();

        // Verify that the timestamp lies between the two captured times
        assertTrue("Timestamp should be set to the creation time",
                timestamp >= before && timestamp <= after);
    }
}
