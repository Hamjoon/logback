package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link NOPAppender#append(Object)}.
 * The method is protected, so we expose it via a concrete subclass.
 */
public class NOPAppender_append_1_STest {

    /** Simple concrete subclass that makes the protected {@code append} method public. */
    private static class ExposedNOPAppender<E> extends NOPAppender<E> {
        void publicAppend(E event) {
            // Call the protected method from the superclass.
            super.append(event);
        }
    }

    @Test
    public void testAppend() {
        // Create an instance of the exposed appender.
        ExposedNOPAppender<String> appender = new ExposedNOPAppender<>();

        // The NOPAppender does not require start() for the protected append method,
        // but we start it to mimic normal usage.
        appender.start();

        // 1. Append a normal (non‑null) event – should complete without exception.
        String event = "test-event";
        appender.publicAppend(event);

        // 2. Append a null event – NOPAppender's implementation should safely ignore it.
        appender.publicAppend(null);

        // 3. Verify that the appender's internal state has not changed.
        //    NOPAppender does not keep any state related to events, so we simply
        //    assert that it is still started.
        assertTrue("Appender should remain started after append calls", appender.isStarted());

        // 4. Ensure that calling doAppend (which internally calls append) also does nothing.
        //    This is not the method under test but confirms that the protected method
        //    does not interfere with the public API.
        appender.doAppend("another-event");
        // No exception means the test passes.
    }
}
