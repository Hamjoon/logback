package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getOrigin_8_SBTest {

    @Test
    public void testGetOrigin() {
        // By default the origin should be null
        StatusBase defaultStatus = new StatusBase();
        assertNull("Origin should be null when not set", defaultStatus.getOrigin());

        // Set an explicit origin and verify that getOrigin returns the same instance
        Object expectedOrigin = new Object();
        StatusBase status = new StatusBase();
        status.setOrigin(expectedOrigin);
        assertSame("getOrigin should return the object that was set as origin",
                expectedOrigin, status.getOrigin());
    }
}
