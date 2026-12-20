package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.NOPAppender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Method;

/**
 * Tests the protected {@code append(E)} method of {@link NOPAppender}.
 * The method is a no‑op, so the test only verifies that invoking it
 * does not throw any exception and does not affect the appender state.
 */
public class NOPAppender_append_1_SBTest {

    @Test
    public void testAppend() throws Exception {
        // Arrange: create the appender and a mock event object
        NOPAppender<Object> appender = new NOPAppender<>();
        Object mockEvent = Mockito.mock(Object.class);

        // Use reflection to access the protected append method
        Method appendMethod = NOPAppender.class.getDeclaredMethod("append", Object.class);
        appendMethod.setAccessible(true);

        // Act & Assert: invoking append must not throw any exception
        try {
            appendMethod.invoke(appender, mockEvent);
        } catch (Exception e) {
            fail("NOPAppender.append threw an unexpected exception: " + e);
        }

        // Additionally, verify that the appender's internal state is unchanged.
        // NOPAppender does not keep any state, so we simply assert that it is still
        // an instance of NOPAppender and that it has not been started automatically.
        assertTrue(appender instanceof NOPAppender);
        assertFalse(appender.isStarted());
    }
}
