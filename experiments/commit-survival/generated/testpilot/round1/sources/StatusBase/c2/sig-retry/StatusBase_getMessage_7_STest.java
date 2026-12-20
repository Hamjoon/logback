package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_STest {

    @Test
    public void testGetMessageWhenNull() {
        // InfoStatus is a concrete subclass of the abstract StatusBase.
        // Construct it with a null message to verify the getter returns null.
        InfoStatus status = new InfoStatus(null, null);
        assertNull("Message should be null when constructed with null", status.getMessage());
    }

    @Test
    public void testGetMessageWhenNonNull() {
        // Construct the concrete subclass with a non‑null message.
        String expectedMessage = "Test message";
        InfoStatus status = new InfoStatus(expectedMessage, null);
        assertEquals("Message should match the one supplied to the constructor",
                     expectedMessage, status.getMessage());
    }
}
