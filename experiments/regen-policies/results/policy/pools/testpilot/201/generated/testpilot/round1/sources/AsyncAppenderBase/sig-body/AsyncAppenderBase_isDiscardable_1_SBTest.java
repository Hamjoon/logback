package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_SBTest {

    /**
     * Concrete subclass exposing the protected {@code isDiscardable} method.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op for testing
        }

        // Expose the protected method for the test
        public boolean isDiscardablePublic(Object eventObject) {
            return super.isDiscardable(eventObject);
        }
    }

    @Test
    public void testIsDiscardable() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Normal (non‑null) event – should be non‑discardable (i.e., false)
        Object event = new Object();
        assertFalse("Default implementation should return false for a regular event",
                appender.isDiscardablePublic(event));

        // Null event – the base implementation still returns false and must not throw
        assertFalse("Default implementation should return false for a null event",
                appender.isDiscardablePublic(null));
    }
}
