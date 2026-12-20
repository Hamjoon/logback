package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getTimestamp_10_SBTest {

    /**
     * Simple concrete subclass that exposes the protected {@code setTimestamp}
     * method so that the test can modify the timestamp.
     */
    private static class TestStatus extends StatusBase {
        TestStatus(int level, String message, Object origin) {
            super(level, message, origin);
        }

        /** Expose the protected setter for testing purposes. */
        void setTimestampPublic(long timestamp) {
            super.setTimestamp(timestamp);
        }
    }

    @Test
    public void testGetTimestamp() {
        // 1. Verify that a freshly created StatusBase has a timestamp close to "now"
        long beforeCreation = System.currentTimeMillis();
        TestStatus status = new TestStatus(0, "test message", null);
        long afterCreation = System.currentTimeMillis();

        long ts = status.getTimestamp();
        // The timestamp should lie between the two captured moments (allowing a small margin)
        assertTrue("Timestamp should be set during construction",
                ts >= beforeCreation && ts <= afterCreation);

        // 2. Verify that setting a custom timestamp is reflected by getTimestamp()
        long customTimestamp = 123_456_789L;
        status.setTimestampPublic(customTimestamp);
        assertEquals("Custom timestamp should be returned by getTimestamp()",
                     customTimestamp, status.getTimestamp());
    }
}
