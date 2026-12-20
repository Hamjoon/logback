package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getOrigin_8_SBTest {

    @Test
    public void testGetOrigin() {
        // Explicit origin supplied via constructor
        String explicitOrigin = "explicitOrigin";
        StatusBase explicitStatus = new StatusBase(explicitOrigin) {};
        assertEquals("The origin should be the object supplied to the constructor",
                explicitOrigin, explicitStatus.getOrigin());

        // No origin supplied – default constructor should set origin to the instance itself
        StatusBase defaultStatus = new StatusBase() {};
        assertSame("The origin should be the instance itself when using the default constructor",
                defaultStatus, defaultStatus.getOrigin());
    }
}
