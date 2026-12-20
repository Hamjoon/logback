package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getTimestamp_10_STest {

    // Minimal concrete implementation of the abstract StatusBase
    private static class TestStatus extends StatusBase {
        @Override public int getLevel() { return 0; }
        @Override public String getMessage() { return "test"; }
        @Override public Throwable getThrowable() { return null; }
    }

    @Test
    public void testGetTimestamp() {
        // Capture the time just before and after construction
        long before = System.currentTimeMillis();
        TestStatus status = new TestStatus();
        long after = System.currentTimeMillis();

        long timestamp = status.getTimestamp();

        // The timestamp should be set during construction and lie between the two captured times
        assertTrue("Timestamp should be >= time before construction", timestamp >= before);
        assertTrue("Timestamp should be <= time after construction", timestamp <= after);
        // Additionally, it should be a positive value
        assertTrue("Timestamp should be positive", timestamp > 0);
    }
}
