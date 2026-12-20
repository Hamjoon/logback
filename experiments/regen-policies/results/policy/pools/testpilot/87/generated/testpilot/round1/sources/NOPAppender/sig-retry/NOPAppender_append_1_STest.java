package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

/**
 * Test for {@link NOPAppender#append(Object)}.
 * The method is protected, so we invoke it via reflection.
 */
public class NOPAppender_append_1_STest {

    /**
     * Utility method that invokes the protected {@code append} method on the given appender.
     *
     * @param appender the NOPAppender instance
     * @param event    the event to append (may be {@code null})
     */
    private static <E> void invokeAppend(NOPAppender<E> appender, E event) throws Exception {
        // The protected method is declared in NOPAppender, so we can obtain it directly.
        Method appendMethod = NOPAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);
        // The method expects an Object, so we can pass the event (which may be null).
        appendMethod.invoke(appender, event);
    }

    @Test
    public void testAppend() throws Exception {
        // 1. Create and start a NOPAppender instance.
        NOPAppender<String> appender = new NOPAppender<>();
        appender.start();

        // 2. Append a normal (non‑null) event – should complete without exception.
        String event = "test-event";
        invokeAppend(appender, event);

        // 3. Append a null event – NOPAppender's implementation should safely ignore it.
        invokeAppend(appender, null);

        // 4. Verify that the appender's internal state has not changed.
        //    NOPAppender does not keep any state related to events, so we simply
        //    assert that it is still started.
        assertTrue("Appender should remain started after append calls", appender.isStarted());

        // 5. Ensure that calling doAppend (which internally calls append) also does nothing.
        //    This is not the method under test but confirms that the protected method
        //    does not interfere with the public API.
        appender.doAppend("another-event");
        // No exception means the test passes.
    }
}
