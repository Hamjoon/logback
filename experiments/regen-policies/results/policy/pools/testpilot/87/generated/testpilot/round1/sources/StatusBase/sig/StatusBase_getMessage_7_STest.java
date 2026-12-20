package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_STest {

    @Test
    public void testGetMessage() {
        // Create a minimal concrete subclass of the abstract StatusBase.
        StatusBase status = new StatusBase() {
            @Override
            public void add(Status status) {
                // No‑op implementation for testing purposes.
            }
        };

        // 1. Verify the default state (no message set yet).
        assertNull("Message should be null before it is set", status.getMessage());

        // 2. Set a message and verify that getMessage returns the exact value.
        String expectedMessage = "Test message for StatusBase";
        status.setMessage(expectedMessage);
        assertEquals("getMessage should return the message that was set", expectedMessage, status.getMessage());

        // 3. Change the message to a different value and verify again.
        String newMessage = "";
        status.setMessage(newMessage);
        assertEquals("getMessage should reflect the updated message", newMessage, status.getMessage());
    }
}
