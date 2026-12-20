package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_STest {

    /**
     * Minimal concrete implementation of {@link StatusBase} required for testing.
     * All abstract methods are given trivial implementations and a public
     * {@code setMessagePublic} method is added to expose the protected
     * {@code setMessage} functionality.
     */
    private static class TestStatus extends StatusBase {
        @Override
        public int getLevel() {
            return 0; // arbitrary level
        }

        @Override
        public String getOrigin() {
            return null; // no origin needed for this test
        }

        @Override
        public Throwable getThrowable() {
            return null; // no throwable needed for this test
        }

        @Override
        public long getDate() {
            return System.currentTimeMillis(); // any timestamp is fine
        }

        /** Expose the protected {@code setMessage} method for the test. */
        public void setMessagePublic(String msg) {
            super.setMessage(msg);
        }
    }

    @Test
    public void testGetMessage() {
        // Create a fresh concrete StatusBase instance
        TestStatus status = new TestStatus();

        // By default the message should be null
        assertNull("Message should be null before it is set", status.getMessage());

        // Set a non‑null message and verify it is returned unchanged
        String expected = "Logback status message";
        status.setMessagePublic(expected);
        assertEquals("Message returned by getMessage() should match the one set",
                     expected, status.getMessage());

        // Reset the message to null and verify the getter reflects that
        status.setMessagePublic(null);
        assertNull("Message should be null after being reset", status.getMessage());
    }
}
