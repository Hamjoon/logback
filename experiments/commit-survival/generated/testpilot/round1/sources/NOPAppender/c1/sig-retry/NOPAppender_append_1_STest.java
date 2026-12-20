package ch.qos.logback.core.helpers;

import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class NOPAppender_append_1_STest {

    /**
     * NOPAppender's {@code append(E)} method is protected and intentionally does nothing.
     * This test verifies that invoking it with a non‑null event does not throw any
     * exception and does not change the appender's state.
     */
    @Test
    public void testAppend() {
        // NOPAppender is final, so we cannot subclass it. Use reflection to call the
        // protected method directly.
        NOPAppender<Object> appender = new NOPAppender<>();

        // The appender should be in the default (not started) state.
        assertFalse(appender.isStarted());

        try {
            Method appendMethod = NOPAppender.class.getDeclaredMethod("append", Object.class);
            appendMethod.setAccessible(true);
            // Invoke the protected append method with a dummy event.
            appendMethod.invoke(appender, new Object());
        } catch (Exception e) {
            fail("NOPAppender.append(E) threw an unexpected exception: " + e);
        }

        // After the call the state must still be unchanged.
        assertFalse(appender.isStarted());
    }
}
