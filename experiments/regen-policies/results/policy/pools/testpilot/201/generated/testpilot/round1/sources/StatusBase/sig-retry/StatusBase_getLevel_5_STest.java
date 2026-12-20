package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getLevel_5_STest {

    @Test
    public void testGetLevel() {
        // By default a new Status (concrete subclass of StatusBase) created with INFO level
        Status statusInfo = new Status(StatusBase.INFO, "info message", null);
        assertEquals("Default level should be INFO (0)", StatusBase.INFO, statusInfo.getLevel());

        // Create a Status with WARN level and verify
        Status statusWarn = new Status(StatusBase.WARN, "warn message", null);
        assertEquals("Level after setting to WARN should be 1", StatusBase.WARN, statusWarn.getLevel());

        // Create a Status with ERROR level and verify
        Status statusError = new Status(StatusBase.ERROR, "error message", null);
        assertEquals("Level after setting to ERROR should be 2", StatusBase.ERROR, statusError.getLevel());
    }
}
