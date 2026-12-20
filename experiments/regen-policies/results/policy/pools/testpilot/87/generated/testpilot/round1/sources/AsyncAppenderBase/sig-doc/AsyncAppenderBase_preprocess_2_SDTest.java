package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the default implementation of {@link AsyncAppenderBase#preprocess(Object)}.
 * The base class does not modify the event object; this test verifies that behaviour.
 */
public class AsyncAppenderBase_preprocess_2_SDTest {

    /** Simple mutable event used for verification. */
    private static class Event {
        int value;
        Event(int value) { this.value = value; }
    }

    /** Concrete AsyncAppenderBase that simply exposes the protected {@code preprocess} method. */
    private static class TestAppender extends AsyncAppenderBase<Event> {
        @Override
        protected void append(Event eventObject) {
            // No‑op: we are not testing actual appending.
        }

        /** Calls the protected {@code preprocess} method of the super‑class. */
        void invokePreprocess(Event e) {
            super.preprocess(e);
        }
    }

    @Test
    public void testPreprocess() {
        // Arrange: create an event with a known state.
        Event original = new Event(42);
        TestAppender appender = new TestAppender();

        // Act: invoke the base‑class preprocess implementation.
        appender.invokePreprocess(original);

        // Assert: the event must remain unchanged (no side‑effects).
        assertEquals("preprocess should not modify the event object", 42, original.value);
    }
}
