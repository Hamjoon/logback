package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_STest {

    /**
     * Minimal concrete implementation of {@link StatusBase} that simply
     * forwards the required constructor arguments to the superclass and
     * provides a no‑op {@code add} implementation.
     */
    private static class TestStatus extends StatusBase {
        TestStatus(int level, String origin, Object message) {
            super(level, origin, message);
        }

        @Override
        public void add(Status status) {
            // No‑op – not needed for this test.
        }
    }

    @Test
    public void testGetMessage() {
        // 1. Verify the default state (no message set yet).
        TestStatus statusWithoutMessage = new TestStatus(Status.INFO, "origin", null);
        assertNull("Message should be null before it is set", statusWithoutMessage.getMessage());

        // 2. Set a message via the constructor and verify that getMessage returns it.
        String expectedMessage = "Test message for StatusBase";
        TestStatus statusWithMessage = new TestStatus(Status.INFO, "origin", expectedMessage);
        assertEquals("getMessage should return the message that was set",
                expectedMessage, statusWithMessage.getMessage());

        // 3. Change the message to a different value (by creating a new instance) and verify again.
        String newMessage = "";
        TestStatus statusWithNewMessage = new TestStatus(Status.INFO, "origin", newMessage);
        assertEquals("getMessage should reflect the updated message",
                newMessage, statusWithNewMessage.getMessage());
    }
}
