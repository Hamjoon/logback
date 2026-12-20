package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code preprocess(E)} method of {@link AsyncAppenderBase}.
 * The default implementation in the core class is a no‑op, so the test verifies that
 * invoking it does not alter the supplied event object and does not throw any
 * exception (including when the argument is {@code null}).
 */
public class AsyncAppenderBase_preprocess_2_STest {

    /**
     * Simple mutable event used to verify that {@code preprocess} does not modify
     * the object.
     */
    private static class DummyEvent {
        int value = 42;
    }

    /**
     * Concrete subclass exposing the protected {@code preprocess} method for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<DummyEvent> {
        // No‑op implementation of the abstract {@code append} method.
        @Override
        protected void append(DummyEvent eventObject) {
            // intentionally left blank
        }

        /**
         * Public wrapper that forwards to the protected {@code preprocess} method.
         */
        public void callPreprocess(DummyEvent event) {
            super.preprocess(event);
        }
    }

    @Test
    public void testPreprocess() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // 1. Verify that calling preprocess with a non‑null event does not change it.
        DummyEvent event = new DummyEvent();
        int originalValue = event.value;
        appender.callPreprocess(event);
        assertEquals("preprocess should not modify the event", originalValue, event.value);

        // 2. Verify that calling preprocess with a null argument does not throw.
        // (If an exception is thrown the test will automatically fail.)
        appender.callPreprocess(null);
    }
}
