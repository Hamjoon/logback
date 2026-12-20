package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the protected {@code preprocess(E)} method of {@link AsyncAppenderBase}.
 * The base implementation is a no‑op, so the test verifies that the event object
 * is left untouched and that invoking the method with {@code null} does not
 * throw an exception.
 */
public class AsyncAppenderBase_preprocess_2_SBDTest {

    /**
     * Concrete subclass exposing the protected {@code preprocess} method via a
     * public wrapper. The {@code append} method is overridden because
     * {@link AsyncAppenderBase} is abstract.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        void callPreprocess(Object event) {
            super.preprocess(event);
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op – not needed for this test.
        }
    }

    @Test
    public void testPreprocess() {
        TestAsyncAppender appender = new TestAsyncAppender();

        // 1. Verify that a non‑null mutable event is unchanged after preprocessing.
        StringBuilder mutableEvent = new StringBuilder("original");
        appender.callPreprocess(mutableEvent);
        assertEquals("original", mutableEvent.toString());

        // 2. Verify that calling preprocess with null does not throw.
        try {
            appender.callPreprocess(null);
        } catch (Exception e) {
            fail("preprocess(null) should not throw, but threw: " + e);
        }
    }
}
