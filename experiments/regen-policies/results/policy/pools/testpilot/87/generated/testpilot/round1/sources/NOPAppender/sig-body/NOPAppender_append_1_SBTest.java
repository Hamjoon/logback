package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;

/**
 * Tests for {@link NOPAppender#append(Object)}.
 * The method is protected and does nothing, so the test verifies that it can be
 * invoked with both a non‑null and a null event without throwing any exception.
 */
public class NOPAppender_append_1_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Create a NOPAppender instance for a generic type (String in this case)
        NOPAppender<String> appender = new NOPAppender<>();

        // Obtain the protected 'append' method via reflection
        Method appendMethod = NOPAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);

        // Invoke with a non‑null event – should complete silently
        appendMethod.invoke(appender, "sample event");

        // Invoke with a null event – should also complete silently
        appendMethod.invoke(appender, new Object[]{null});

        // If no exception was thrown, the test passes
        assertTrue("NOPAppender.append should complete without throwing", true);
    }
}
