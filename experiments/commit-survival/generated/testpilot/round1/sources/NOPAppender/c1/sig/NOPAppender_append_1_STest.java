package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class NOPAppender_append_1_STest {

    /**
     * NOPAppender's {@code append(E)} method is protected and intentionally does nothing.
     * This test verifies that invoking it with a non‑null event does not throw any
     * exception and does not change the appender's state.
     */
    @Test
    public void testAppend() {
        // Create a concrete subclass that exposes the protected append method.
        class ExposedNOPAppender extends NOPAppender<Object> {
            void publicAppend(Object event) {
                // Call the protected method from the superclass.
                super.append(event);
            }
        }

        ExposedNOPAppender appender = new ExposedNOPAppender();

        // The appender should be in the default (not started) state.
        assertFalse(appender.isStarted());

        // Invoke the protected append method with a dummy event.
        try {
            appender.publicAppend(new Object());
        } catch (Exception e) {
            fail("NOPAppender.append(E) threw an unexpected exception: " + e);
        }

        // After the call the state must still be unchanged.
        assertFalse(appender.isStarted());
    }
}
