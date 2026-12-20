package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_STest {

    @Test
    public void testGetMessage() {
        // Create a fresh StatusBase instance
        StatusBase status = new StatusBase();

        // By default the message should be null
        assertNull("Message should be null before it is set", status.getMessage());

        // Set a non‑null message and verify it is returned unchanged
        String expected = "Logback status message";
        status.setMessage(expected);
        assertEquals("Message returned by getMessage() should match the one set", expected, status.getMessage());

        // Reset the message to null and verify the getter reflects that
        status.setMessage(null);
        assertNull("Message should be null after being reset", status.getMessage());
    }
}
