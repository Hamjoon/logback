package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getOrigin_8_SBTest {

    @Test
    public void testGetOrigin() {
        // By default the origin should be null
        Status defaultStatus = new Status(Status.INFO, "default message");
        assertNull("Origin should be null when not set", defaultStatus.getOrigin());

        // Set an explicit origin via the constructor and verify that getOrigin returns the same instance
        Object expectedOrigin = new Object();
        Status statusWithOrigin = new Status(Status.INFO, "message with origin", null, expectedOrigin);
        assertSame("getOrigin should return the object that was set as origin",
                expectedOrigin, statusWithOrigin.getOrigin());
    }
}
