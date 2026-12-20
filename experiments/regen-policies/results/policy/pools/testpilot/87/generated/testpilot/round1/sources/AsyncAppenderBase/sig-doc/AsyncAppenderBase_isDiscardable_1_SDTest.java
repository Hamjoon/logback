package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_SDTest {

    /**
     * A minimal concrete implementation of {@link AsyncAppenderBase} that
     * simply exposes the protected {@code isDiscardable} method for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op: we are not interested in actual appending for this test.
        }

        /**
         * Public wrapper that forwards to the protected {@code isDiscardable}
         * method defined in {@link AsyncAppenderBase}.
         */
        public boolean callIsDiscardable(Object event) {
            return isDiscardable(event);
        }
    }

    @Test
    public void testIsDiscardable() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // The base implementation of isDiscardable should always return false.
        Object dummyEvent = new Object();
        assertFalse("Base AsyncAppenderBase should not consider events discardable",
                appender.callIsDiscardable(dummyEvent));

        // Also verify that a different object yields the same result.
        String anotherEvent = "test-event";
        assertFalse("Base AsyncAppenderBase should not consider events discardable",
                appender.callIsDiscardable(anotherEvent));
    }
}
