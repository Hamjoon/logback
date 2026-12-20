package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class AsyncAppenderBase_preprocess_2_SDTest {

    /**
     * A concrete AsyncAppenderBase that does not override {@code preprocess}.
     * It simply exposes a public method to invoke the protected {@code preprocess}
     * implementation of the base class.
     */
    private static class NoOpAsyncAppender extends AsyncAppenderBase<StringBuilder> {
        @Override
        protected void append(StringBuilder eventObject) {
            // No‑op: we are not interested in actual appending for this test.
        }

        /** Calls the protected {@code preprocess} method of the super class. */
        void invokePreprocess(StringBuilder event) {
            preprocess(event);
        }
    }

    @Test
    public void testPreprocess() {
        // Arrange: create a mutable event object and a concrete appender.
        StringBuilder event = new StringBuilder("original");
        String before = event.toString();

        NoOpAsyncAppender appender = new NoOpAsyncAppender();

        // Act: invoke the protected preprocess method via the public wrapper.
        appender.invokePreprocess(event);

        // Assert: the event must be unchanged because the base implementation is a no‑op.
        assertEquals("preprocess should not modify the event object", before, event.toString());
    }
}
