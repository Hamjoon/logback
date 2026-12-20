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
     * A minimal concrete implementation of {@link AsyncAppenderBase} required for testing.
     */
    private static class TestAsyncAppender extends AsyncAppenderBase<Object> {
        @Override
        protected void append(Object eventObject) {
            // No‑op – we are only interested in the attach/detach behaviour.
        }
    }

    @Test
    public void testDetachAppender() {
        // Create a mock appender with a known name.
        @SuppressWarnings("unchecked")
        Appender<Object> mockAppender = (Appender<Object>) Mockito.mock(Appender.class);
        Mockito.when(mockAppender.getName()).thenReturn("myAppender");

        // Instantiate the concrete AsyncAppenderBase.
        TestAsyncAppender asyncAppender = new TestAsyncAppender();

        // Attach the mock appender.
        asyncAppender.addAppender(mockAppender);
        assertTrue("Appender should be attached after addAppender()", asyncAppender.isAttached(mockAppender));

        // Detach using the correct name – should succeed.
        boolean detached = asyncAppender.detachAppender("myAppender");
        assertTrue("detachAppender(String) should return true for an attached appender", detached);
        assertFalse("Appender should no longer be attached after successful detach", asyncAppender.isAttached(mockAppender));

        // Attempt to detach a non‑existent appender – should fail.
        boolean notDetached = asyncAppender.detachAppender("nonExisting");
        assertFalse("detachAppender(String) should return false when no appender with the given name exists", notDetached);
    }
}
