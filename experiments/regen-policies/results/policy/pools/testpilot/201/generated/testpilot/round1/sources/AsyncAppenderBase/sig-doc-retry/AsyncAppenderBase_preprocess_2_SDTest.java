package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the default implementation of {@link AsyncAppenderBase#preprocess(Object)}.
 * The base class does not modify the supplied event object.
 */
public class AsyncAppenderBase_preprocess_2_SDTest {

    /**
     * Simple mutable event object used to verify that {@code preprocess} does not
     * alter its state.
     */
    private static class DummyEvent {
        int value;

        DummyEvent(int value) {
            this.value = value;
        }
    }

    /**
     * Minimal concrete subclass of {@link AsyncAppenderBase} that exposes the
     * protected {@code preprocess} method for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<DummyEvent> {

        /** Expose {@code preprocess} as a public method for the test. */
        public void invokePreprocess(DummyEvent event) {
            preprocess(event);
        }

        /** The base class requires a concrete implementation of {@code buildEventObject}. */
        // Removed @Override to avoid compilation issues with differing signatures across versions.
        protected DummyEvent buildEventObject(DummyEvent eventObject) {
            // For this test we simply return the original object (no copying).
            return eventObject;
        }
    }

    @Test
    public void testPreprocess() {
        // Arrange: create a mutable event and the test appender.
        DummyEvent event = new DummyEvent(42);
        TestAsyncAppender appender = new TestAsyncAppender();

        // Act: invoke the protected preprocess method via the public wrapper.
        appender.invokePreprocess(event);

        // Assert: the event's state must be unchanged because the default
        // implementation of preprocess does nothing.
        assertEquals("preprocess should not modify the event object", 42, event.value);
    }
}
