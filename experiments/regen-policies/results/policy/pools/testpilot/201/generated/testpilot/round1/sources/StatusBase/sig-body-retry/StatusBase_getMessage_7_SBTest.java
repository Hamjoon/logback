package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_SBTest {

    @Test
    public void testGetMessage() {
        // Normal non‑null message
        String expectedMessage = "Test message";
        // Use a concrete subclass of StatusBase (ErrorStatus) for instantiation
        ErrorStatus status = new ErrorStatus(expectedMessage);
        assertEquals(
                "The message returned should match the one supplied to the constructor",
                expectedMessage,
                status.getMessage()
        );

        // Null message handling
        // Use a concrete subclass of StatusBase (WarnStatus) for instantiation
        WarnStatus nullMessageStatus = new WarnStatus((String) null);
        assertNull(
                "When the message is null, getMessage() should return null",
                nullMessageStatus.getMessage()
        );
    }
}
