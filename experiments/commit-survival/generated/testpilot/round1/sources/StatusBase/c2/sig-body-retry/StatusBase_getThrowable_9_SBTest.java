package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getThrowable_9_SBTest {

    /**
     * Minimal concrete implementation of {@link StatusBase} that exposes the
     * protected {@code setThrowable} method for testing purposes.
     */
    private static class TestStatus extends StatusBase {
        @Override
        public void add(Status status) {
            // No‑op implementation – not needed for this test.
        }

        /** Public wrapper around the protected {@code setThrowable}. */
        public void setThrowablePublic(Throwable t) {
            super.setThrowable(t);
        }
    }

    @Test
    public void testGetThrowable() {
        // Create a fresh concrete StatusBase instance
        TestStatus status = new TestStatus();

        // Initially, no throwable should be associated
        assertNull("Throwable should be null before being set", status.getThrowable());

        // Create a sample throwable and set it via the public wrapper
        Throwable sample = new IllegalArgumentException("sample exception");
        status.setThrowablePublic(sample);

        // Verify that getThrowable returns the exact instance that was set
        assertSame("getThrowable should return the throwable that was set", sample, status.getThrowable());

        // Reset the throwable to null and verify again
        status.setThrowablePublic(null);
        assertNull("Throwable should be null after being cleared", status.getThrowable());
    }
}
