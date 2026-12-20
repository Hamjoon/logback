package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getLevel_5_STest {

    @Test
    public void testGetLevel() {
        // Instance created with an explicit level (using the available constructor)
        StatusBase explicitLevelStatus = new StatusBase(2, "explicit level", null) { };
        assertEquals("Explicit level should be returned unchanged", 2, explicitLevelStatus.getLevel());

        // Instance created with the default level (0) using the same constructor
        StatusBase defaultLevelStatus = new StatusBase(0, "default level", null) { };
        assertEquals("Default level should be 0 when no level is supplied", 0, defaultLevelStatus.getLevel());
    }
}
