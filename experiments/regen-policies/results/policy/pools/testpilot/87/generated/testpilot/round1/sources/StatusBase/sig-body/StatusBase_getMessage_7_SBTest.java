package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_SBTest {

    @Test
    public void testGetMessage() {
        // Create a StatusBase instance using the no‑arg constructor
        StatusBase status = new StatusBase();

        // Verify that the default message is null
        assertNull("Message should be null before being set", status.getMessage());

        // Set a non‑null message and verify it is returned correctly
        String expectedMessage = "Test message for StatusBase";
        status.setMessage(expectedMessage);
        assertEquals("Message should match the value set via setMessage()", expectedMessage, status.getMessage());

        // Change the message to another value, including an empty string, and verify again
        String anotherMessage = "";
        status.setMessage(anotherMessage);
        assertEquals("Message should be updated to the new value (empty string)", anotherMessage, status.getMessage());

        // Finally, set the message back to null and ensure getMessage() reflects that
        status.setMessage(null);
        assertNull("Message should be null after being set to null", status.getMessage());
    }
}
