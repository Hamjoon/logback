package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the default implementation of {@link AsyncAppenderBase#preprocess(Object)}.
 * The base class should leave the event object untouched.
 */
public class AsyncAppenderBase_preprocess_2_SBDTest {

    /** Simple mutable event used for verification. */
    static class Event {
        int value;
        Event(int value) { this.value = value; }
    }

    /** Minimal concrete subclass of AsyncAppenderBase to allow instantiation. */
    static class TestAsyncAppender extends AsyncAppenderBase<Event> {
        @Override
        protected void append(Event eventObject) {
            // No‑op: we are only interested in the preprocess behavior.
        }
    }

    @Test
    public void testPreprocess() {
        // Arrange: create an event with a known state and an appender instance.
        Event original = new Event(42);
        TestAsyncAppender appender = new TestAsyncAppender();

        // Act: invoke the protected preprocess method (accessible because the test
        // class is in the same package as AsyncAppenderBase).
        appender.preprocess(original);

        // Assert: the event should be unchanged after preprocessing.
        assertEquals("preprocess should not modify the event", 42, original.value);
    }
}
