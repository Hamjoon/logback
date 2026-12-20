package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getOrigin_8_SBTest {

    @Test
    public void testGetOrigin() {
        // Origin supplied via constructor should be returned unchanged
        Object origin = new Object();
        StatusBase status = new StatusBase(origin, StatusBase.INFO, "test message");
        assertSame("Origin should be the same object passed to constructor", origin, status.getOrigin());

        // When no origin is set (default constructor) the getter should return null
        StatusBase defaultStatus = new StatusBase();
        assertNull("Origin should be null when not set", defaultStatus.getOrigin());
    }
}
