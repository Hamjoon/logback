package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests the default implementation of {@code AsyncAppenderBase#preprocess(E)}.
 * The base class does not modify the event object, so the test verifies that
 * the event remains unchanged after the call.
 */
public class AsyncAppenderBase_preprocess_2_SBDTest {

    /**
     * Simple mutable event used for verification.
     */
    static class Event {
        int value;

        Event(int value) {
            this.value = value;
        }
    }

    /**
     * Subclass that exposes the protected {@code preprocess} method as a public
     * method so that it can be invoked from the test.
     */
    static class TestAppender extends AsyncAppenderBase<Event> {
        /** Expose the protected method. */
        public void callPreprocess(Event e) {
            super.preprocess(e);
        }

        // The base class is concrete; no additional implementation is required.
    }

    @Test
    public void testPreprocess() {
        // Arrange: create the appender and a mutable event.
        TestAppender appender = new TestAppender();
        Event event = new Event(42);

        // Act: invoke the (exposed) preprocess method.
        appender.callPreprocess(event);

        // Assert: the event must be unchanged.
        assertEquals("preprocess should not modify the event", 42, event.value);
    }
}
