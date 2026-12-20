package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_SBTest {

    /**
     * Simple concrete implementation of the abstract {@link StatusBase}
     * that exposes the protected {@code setMessage} method for testing
     * purposes.
     */
    private static class TestStatus extends StatusBase {
        @Override
        public int getLevel() {
            // The concrete level is irrelevant for this test.
            return 0;
        }

        /** Expose the protected {@code setMessage} method. */
        public void setMessagePublic(String msg) {
            super.setMessage(msg);
        }
    }

    @Test
    public void testGetMessage() {
        // Create a concrete StatusBase instance using the test subclass
        TestStatus status = new TestStatus();

        // Verify that the default message is null
        assertNull("Message should be null before being set", status.getMessage());

        // Set a non‑null message and verify it is returned correctly
        String expectedMessage = "Test message for StatusBase";
        status.setMessagePublic(expectedMessage);
        assertEquals("Message should match the value set via setMessage()", expectedMessage,
                status.getMessage());

        // Change the message to another value, including an empty string, and verify again
        String anotherMessage = "";
        status.setMessagePublic(anotherMessage);
        assertEquals("Message should be updated to the new value (empty string)", anotherMessage,
                status.getMessage());

        // Finally, set the message back to null and ensure getMessage() reflects that
        status.setMessagePublic(null);
        assertNull("Message should be null after being set to null", status.getMessage());
    }
}
