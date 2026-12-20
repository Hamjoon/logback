package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getTimestamp_10_STest {

    @Test
    public void testGetTimestamp() {
        // Capture the time just before the object is created
        long beforeCreation = System.currentTimeMillis();

        // Create the StatusBase instance
        StatusBase status = new StatusBase();

        // Capture the time immediately after creation
        long afterCreation = System.currentTimeMillis();

        // Retrieve the timestamp from the instance
        long timestamp = status.getTimestamp();

        // The timestamp should be set during construction and therefore lie between
        // the two captured times (inclusive). This also verifies that the value does
        // not change on subsequent calls.
        assertTrue("Timestamp should be >= time before creation", timestamp >= beforeCreation);
        assertTrue("Timestamp should be <= time after creation", timestamp <= afterCreation);

        // Verify that repeated calls return the same value
        assertEquals("Subsequent calls to getTimestamp() must return the same value",
                     timestamp, status.getTimestamp());
    }
}
