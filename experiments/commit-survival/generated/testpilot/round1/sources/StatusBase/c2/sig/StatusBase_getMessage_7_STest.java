package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_STest {

    @Test
    public void testGetMessage() {
        // Create a StatusBase instance
        StatusBase status = new StatusBase();

        // Verify default message is null
        assertNull("Default message should be null", status.getMessage());

        // Set a non‑null message and verify it is returned correctly
        String expectedMessage = "Test message";
        status.setMessage(expectedMessage);
        assertEquals("Message should match the one set via setMessage()", expectedMessage, status.getMessage());

        // Set the message to null explicitly and verify the getter reflects it
        status.setMessage(null);
        assertNull("Message should be null after setting it to null", status.getMessage());
    }
}
