package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_isDiscardable_1_SDTest {

    /**
     * Concrete subclass that simply forwards the protected {@code isDiscardable}
     * method so it can be invoked from the test.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the discardable logic.
        }

        /**
         * Exposes the protected {@code isDiscardable} method for testing.
         */
        boolean isDiscardablePublic(Object eventObject) {
            return super.isDiscardable(eventObject);
        }
    }

    @Test
    public void testIsDiscardable() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // Any object can be used as the event; the base implementation always returns false.
        Object dummyEvent = new Object();

        boolean discardable = appender.isDiscardablePublic(dummyEvent);

        assertFalse("AsyncAppenderBase's default isDiscardable should return false", discardable);
    }
}
