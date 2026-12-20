package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_SBDTest {

    /**
     * Concrete subclass exposing the protected {@code isDiscardable} method.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No-op: we are not testing actual appending.
        }

        /**
         * Public wrapper to invoke the protected {@code isDiscardable} implementation
         * from the base class.
         */
        public boolean callIsDiscardable(Object event) {
            return super.isDiscardable(event);
        }
    }

    @Test
    public void testIsDiscardable() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // The base implementation of isDiscardable should always return false,
        // regardless of the event object supplied.
        Object dummyEvent = new Object();
        boolean result = appender.callIsDiscardable(dummyEvent);

        assertFalse("Base AsyncAppenderBase should report events as non‑discardable", result);
    }
}
