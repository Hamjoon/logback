package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_SBTest {

    @Test
    public void testGetMessage() {
        // Normal non‑null message
        String expectedMessage = "Test message";
        StatusBase status = new StatusBase(StatusBase.ERROR, expectedMessage, null);
        assertEquals("The message returned should match the one supplied to the constructor",
                expectedMessage, status.getMessage());

        // Null message handling
        StatusBase nullMessageStatus = new StatusBase(StatusBase.WARN, null, null);
        assertNull("When the message is null, getMessage() should return null",
                nullMessageStatus.getMessage());
    }
}
