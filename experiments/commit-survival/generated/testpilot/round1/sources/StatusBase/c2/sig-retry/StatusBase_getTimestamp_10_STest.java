package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getTimestamp_10_STest {

    @Test
    public void testGetTimestamp() {
        // Capture the time just before the object is created
        long before = System.currentTimeMillis();

        // Create a concrete instance of StatusBase via an anonymous subclass
        StatusBase status = new StatusBase() {
            @Override
            public int getLevel() {
                return 0; // dummy level
            }

            @Override
            public String getMessage() {
                return ""; // dummy message
            }

            @Override
            public String getOrigin() {
                return ""; // dummy origin
            }

            @Override
            public Throwable getThrowable() {
                return null; // no throwable
            }
        };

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
