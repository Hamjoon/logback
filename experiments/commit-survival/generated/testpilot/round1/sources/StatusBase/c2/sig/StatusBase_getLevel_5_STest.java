package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getLevel_5_STest {

    @Test
    public void testGetLevel() {
        // Instance created with an explicit level
        StatusBase explicitLevelStatus = new StatusBase(2) { };
        assertEquals("Explicit level should be returned unchanged", 2, explicitLevelStatus.getLevel());

        // Instance created with the no‑arg constructor (default level is 0)
        StatusBase defaultLevelStatus = new StatusBase() { };
        assertEquals("Default level should be 0 when no level is supplied", 0, defaultLevelStatus.getLevel());
    }
}
