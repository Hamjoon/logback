package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the default implementation of {@link AsyncAppenderBase#preprocess(Object)}.
 * The base class does not modify the supplied event object.
 */
public class AsyncAppenderBase_preprocess_2_SBDTest {

    /** Simple mutable event used to verify that {@code preprocess} does not alter it. */
    private static class MutableEvent {
        int payload;

        MutableEvent(int payload) {
            this.payload = payload;
        }
    }

    /** Minimal concrete subclass of {@link AsyncAppenderBase} that exposes {@code preprocess}. */
    private static class TestAppender extends AsyncAppenderBase<MutableEvent> {
        @Override
        protected void append(MutableEvent eventObject) {
            // No‑op: we are only interested in the protected preprocess method.
        }

        /** Public wrapper that forwards to the protected {@code preprocess}. */
        void callPreprocess(MutableEvent event) {
            preprocess(event);
        }
    }

    @Test
    public void testPreprocess() {
        // Arrange: create a mutable event with a known state and the test appender.
        MutableEvent event = new MutableEvent(42);
        TestAppender appender = new TestAppender();

        // Act: invoke the (protected) preprocess method via the public wrapper.
        appender.callPreprocess(event);

        // Assert: the event must remain unchanged because the base implementation does nothing.
        assertEquals("preprocess should not modify the event object", 42, event.payload);
    }
}
