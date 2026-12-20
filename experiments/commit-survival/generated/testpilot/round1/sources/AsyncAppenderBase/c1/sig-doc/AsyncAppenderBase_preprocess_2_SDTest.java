package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests the default implementation of {@link AsyncAppenderBase#preprocess(Object)}.
 * The base class does not modify the event object; this test verifies that behaviour.
 */
public class AsyncAppenderBase_preprocess_2_SDTest {

    /**
     * Concrete AsyncAppenderBase implementation that simply exposes the protected
     * {@code preprocess} method for testing.
     */
    private static class TestAppender extends AsyncAppenderBase<StringBuilder> {
        @Override
        protected void append(StringBuilder eventObject) {
            // No‑op: we are only interested in the preprocess behaviour.
        }

        /** Exposes the protected {@code preprocess} method. */
        void callPreprocess(StringBuilder eventObject) {
            super.preprocess(eventObject);
        }
    }

    @Test
    public void testPreprocess() {
        TestAppender appender = new TestAppender();
        StringBuilder event = new StringBuilder("original");

        // Invoke the method under test.
        appender.callPreprocess(event);

        // The default implementation must leave the event unchanged.
        assertEquals("original", event.toString());
    }
}
