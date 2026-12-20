package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getOrigin_8_SBTest {

    @Test
    public void testGetOrigin() {
        // Explicit origin supplied via constructor
        String explicitOrigin = "explicitOrigin";
        // use the (int level, String message, Object origin) constructor
        StatusBase explicitStatus = new StatusBase(0, "msg", explicitOrigin) {};
        assertEquals("The origin should be the object supplied to the constructor",
                explicitOrigin, explicitStatus.getOrigin());

        // No origin supplied – pass null for origin; getOrigin() should fall back to the instance itself
        StatusBase defaultStatus = new StatusBase(0, "msg", null) {};
        assertSame("The origin should be the instance itself when the constructor origin is null",
                defaultStatus, defaultStatus.getOrigin());
    }
}
