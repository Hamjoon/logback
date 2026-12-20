package ch.qos.logback.core;

import ch.qos.logback.core.AsyncAppenderBase;
import ch.qos.logback.core.Appender;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AsyncAppenderBase#detachAppender(String)}.
 */
public class AsyncAppenderBase_detachAppender_23_STest {

    /**
     * Verifies that {@code detachAppender(String)} removes the appender with the given name,
     * returns {@code true} when the appender existed, returns {@code false} when it does not,
     * and stops the detached appender.
     */
    @Test
    public void testDetachAppender() {
        // --------------------------------------------------------------------
        // Arrange – create a concrete AsyncAppenderBase and a mock appender.
        // --------------------------------------------------------------------
        class TestAsyncAppender extends AsyncAppenderBase<Object> {
            @Override
            protected void append(Object eventObject) {
                // No‑op for the test.
            }
        }

        TestAsyncAppender async = new TestAsyncAppender();

        // The async appender must be started so that it will start/stop attached
        // appenders when they are added or removed.
        async.start();

        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("testAppender");

        // --------------------------------------------------------------------
        // Act – add the mock appender and then detach it.
        // --------------------------------------------------------------------
        async.addAppender(mockAppender);
        assertSame("Appender should be attached before detaching", mockAppender,
                async.getAppender("testAppender"));

        boolean firstDetachResult = async.detachAppender("testAppender");

        // --------------------------------------------------------------------
        // Assert – the appender was removed, the method returned true,
        // and the appender was stopped.
        // --------------------------------------------------------------------
        assertTrue("detachAppender should return true for an existing appender", firstDetachResult);
        assertNull("Appender should no longer be present after detaching",
                async.getAppender("testAppender"));
        Mockito.verify(mockAppender, Mockito.times(1)).stop();

        // --------------------------------------------------------------------
        // Act – attempt to detach a non‑existent appender.
        // --------------------------------------------------------------------
        boolean secondDetachResult = async.detachAppender("nonexistent");

        // --------------------------------------------------------------------
        // Assert – the method returns false and no additional stop() call occurs.
        // --------------------------------------------------------------------
        assertFalse("detachAppender should return false when the appender does not exist",
                secondDetachResult);
        Mockito.verify(mockAppender, Mockito.times(1)).stop(); // still only one stop call
    }
}
