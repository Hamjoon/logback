package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_SBTest {

    @Test
    public void testGetMessage() {
        // Test with a non‑null message
        StatusBase statusWithMessage = new StatusBase(0, "test message", null) {};
        assertEquals("test message", statusWithMessage.getMessage());

        // Test with a null message
        StatusBase statusWithNullMessage = new StatusBase(0, null, null) {};
        assertNull(statusWithNullMessage.getMessage());
    }
}
