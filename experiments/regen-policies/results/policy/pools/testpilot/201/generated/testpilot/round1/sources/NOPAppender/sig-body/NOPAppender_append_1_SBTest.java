package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.NOPAppender;
import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code append(E)} method of {@link NOPAppender}.
 * The method is a no‑op, so the test only verifies that invoking it
 * does not throw any exception and does not affect the appender state.
 */
public class NOPAppender_append_1_SBTest {

    /**
     * A concrete subclass that exposes the protected {@code append} method
     * as a public method for testing purposes.
     */
    private static class TestNOPAppender<E> extends NOPAppender<E> {
        void callAppend(E event) {
            // invoke the protected method from the superclass
            super.append(event);
        }
    }

    @Test
    public void testAppend() {
        // Arrange: create the test appender and a mock event object
        TestNOPAppender<Object> appender = new TestNOPAppender<>();
        Object mockEvent = Mockito.mock(Object.class);

        // Act & Assert: invoking append must not throw any exception
        try {
            appender.callAppend(mockEvent);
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
