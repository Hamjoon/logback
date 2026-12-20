package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code isDiscardable(E)} method of {@link AsyncAppenderBase}.
 * The default implementation always returns {@code false}, regardless of the
 * supplied event object (including {@code null}).
 */
public class AsyncAppenderBase_isDiscardable_1_SBTest {

    /**
     * Concrete subclass exposing the protected {@code isDiscardable} method for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        // Required abstract method from UnsynchronizedAppenderBase
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the discardable logic.
        }

        /**
         * Public wrapper that delegates to the protected method in the superclass.
         */
        public boolean callIsDiscardable(Object event) {
            return super.isDiscardable(event);
        }
    }

    @Test
    public void testIsDiscardable() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // The default implementation should never consider an event discardable.
        assertFalse("Non‑null event should not be discardable", appender.callIsDiscardable(new Object()));
        assertFalse("Null event should not be discardable", appender.callIsDiscardable(null));
    }
}
