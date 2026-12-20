package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getTimestamp_10_SBTest {

    @Test
    public void testGetTimestamp() {
        // 1. Verify that a freshly created StatusBase has a timestamp close to "now"
        long beforeCreation = System.currentTimeMillis();
        StatusBase status = new StatusBase() {}; // anonymous concrete subclass
        long afterCreation = System.currentTimeMillis();

        long ts = status.getTimestamp();
        // The timestamp should lie between the two captured moments (allowing a small margin)
        assertTrue("Timestamp should be set during construction",
                ts >= beforeCreation && ts <= afterCreation);

        // 2. Verify that setting a custom timestamp is reflected by getTimestamp()
        long customTimestamp = 123_456_789L;
        status.setTimestamp(customTimestamp);
        assertEquals("Custom timestamp should be returned by getTimestamp()", 
                     customTimestamp, status.getTimestamp());
    }
}
